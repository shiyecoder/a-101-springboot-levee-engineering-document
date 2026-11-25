package com.dike.doc.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallzhv15.BgeSmallZhV15EmbeddingModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 语义嵌入服务
 *
 * <p>基于 LangChain4j 内置的 BGE-small-zh-v1.5 模型（ONNX 推理，jar 自带权重，无需联网/Key），
 * 将一段中文文本编码为 512 维归一化向量；并提供余弦相似度计算与 JSON 序列化工具。</p>
 *
 * <p>该服务在系统中用于"文档智能检索"功能：文档入库时计算并持久化 embedding，
 * 用户检索时把 query 编码后与库中所有文档向量做余弦相似度比较，按相似度排序返回。</p>
 *
 * @author dike
 */
@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private EmbeddingModel embeddingModel;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 单条文本的最大字符数，超出截断，避免推理超时 */
    private static final int MAX_INPUT_CHARS = 512;

    @PostConstruct
    public void init() {
        log.info("[EmbeddingService] 正在加载本地嵌入模型 BGE-small-zh-v1.5 ...");
        long t0 = System.currentTimeMillis();
        this.embeddingModel = new BgeSmallZhV15EmbeddingModel();
        // 预热一次，避免首次调用耗时过长
        this.embeddingModel.embed("初始化");
        log.info("[EmbeddingService] 嵌入模型加载完成，耗时 {} ms", System.currentTimeMillis() - t0);
    }

    /**
     * 把文本编码为 float 向量
     *
     * @param text 待编码文本（自动截断到 {@link #MAX_INPUT_CHARS} 字符）
     * @return 512 维归一化向量；若文本为空返回 null
     */
    public float[] embed(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.length() > MAX_INPUT_CHARS) {
            trimmed = trimmed.substring(0, MAX_INPUT_CHARS);
        }
        Embedding embedding = embeddingModel.embed(TextSegment.from(trimmed)).content();
        return embedding.vector();
    }

    /**
     * 把向量序列化为 JSON 字符串以便落库
     */
    public String toJson(float[] vector) {
        if (vector == null) return null;
        try {
            return objectMapper.writeValueAsString(vector);
        } catch (Exception e) {
            log.warn("[EmbeddingService] 向量序列化失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 把数据库中的 JSON 字符串反序列化为 float 数组
     */
    public float[] fromJson(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            List<Float> list = objectMapper.readValue(json, new TypeReference<List<Float>>() {});
            float[] arr = new float[list.size()];
            for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
            return arr;
        } catch (Exception e) {
            log.warn("[EmbeddingService] 向量反序列化失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 余弦相似度（向量已归一化时等同于点积，但稳妥起见仍用通用公式）
     *
     * @return [-1, 1] 区间的相似度；任一向量为 null 或长度不一致返回 0
     */
    public static double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return 0.0;
        double dot = 0.0, na = 0.0, nb = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na  += a[i] * a[i];
            nb  += b[i] * b[i];
        }
        if (na == 0 || nb == 0) return 0.0;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}
