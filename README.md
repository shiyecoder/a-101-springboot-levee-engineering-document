# 基于SpringBoot+Vue的堤防工程文档管理系统

**项目编号** `A-101`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-101，基于SpringBoot+Vue的堤防工程文档管理系统」。具体材料以回复为准。

## 项目简介

本系统面向堤防工程全生命周期的文档管理需求，覆盖文档从上传、分类、审核、存储到检索、下载的全流程。系统采用前后端分离架构（SpringBoot + Vue3），面向工程技术人员、管理人员、审核人员等多种角色提供差异化服务。

为管理员提供文档、项目、分类、角色、文件、菜单等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **超级管理员**　拥有系统所有权限，可管理用户、角色、菜单等。
- **审核人员**　可审核文档、管理文档分类。
- **普通用户**　可上传文档、检索下载已审核文档。
- **新增角色**　角色名称、角色标识、角色描述。
- **分配菜单**　为角色分配菜单权限（树形勾选）。

#### 核心功能

**用户认证模块**

- **注册**　用户名、密码、真实姓名、手机号、邮箱。
- **登录**　用户名+密码登录，JWT Token鉴权。
- **个人信息**　修改个人资料、修改密码、上传头像（头像同步显示在右上角）。

**系统首页（仪表盘）**

- **图表1**　各分类文档数量柱状图。
- **图表2**　近12个月文档上传趋势折线图。
- **图表3**　文档审核状态分布饼图。
- **图表4**　各流域文档数量统计柱状图。
- **图表5**　文档类型分布环形图。
- **图表6**　近7天文档上传数量统计。

**堤防工程管理**

- **工程列表**　分页展示，支持按工程名称、所在流域、工程状态搜索。
- **新增工程**　工程名称、所在流域、工程等级、工程长度、建设单位、开工日期、竣工日期、工程状态、工程描述、工程图片（图片上传组件）。

**文档分类管理**

- **分类列表**　树形结构展示分类体系。
- **新增分类**　分类名称、上级分类、排序号、描述。
- **删除分类**　删除分类（需校验是否有关联文档）。

**文档管理**

- **文档列表**　分页展示，支持按文档标题、文档分类、关联工程、审核状态、上传时间范围搜索。
- **上传文档**　文档标题、文档分类、关联工程、所在流域、关键词、文档描述、文件上传（支持多格式）。
- **删除文档**　删除文档记录及文件。
- **文档详情**　查看文档完整信息。

**文档审核管理**

- **待审核列表**　分页展示待审核文档。
- **审核操作**　通过/驳回，填写审核意见。
- **审核记录**　查看所有审核历史记录。

**用户管理**

- **用户列表**　分页展示，支持按用户名、真实姓名、角色搜索。
- **新增用户**　用户名、密码、真实姓名、手机号、邮箱、角色分配、头像上传。

**菜单管理**

- **新增菜单**　菜单名称、上级菜单、路由路径、组件路径、图标、排序号、菜单类型（目录/菜单/按钮）。
- **注意**　菜单管理和分配菜单中隐藏"菜单管理"选项。

- **日志列表**　分页展示操作日志，支持按操作人、操作类型、时间范围搜索。

- **展示列**　用户名 / 密码（BCrypt） / 真实姓名 / 手机号码 / 邮箱 / 头像地址 / 状态（1=启用 0=禁用） / 创建时间。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:11](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/01.jpg)
[![演示视频 00:35](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-101/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-101」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
