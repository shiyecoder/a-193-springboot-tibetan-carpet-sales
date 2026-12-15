# 基于SpringBoot+Vue的藏毯销售平台

**项目编号** `A-193`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-193，基于SpringBoot+Vue的藏毯销售平台」。具体材料以回复为准。

## 项目简介

本系统是一个专业化的藏毯销售电商平台，采用前后端分离架构（SpringBoot + Vue3），面向藏毯产业提供线上销售、文化展示与管理服务。系统包含三种用户角色：消费者、商家、管理员。

为管理员提供仪表盘、订单、用户、智能、购物车、消息等后台管理能力，保证基础数据可维护、业务记录可追溯。

**功能范围覆盖**　商品发布管理、购物车与下单支付、订单发货、商品评价、藏毯文化知识、AI 辅助生图。

#### 适用角色

- **消费者**　浏览商品、购物车、下单、评价、查看文化知识。
- **商家**　商品管理、订单处理、查看销售数据。
- **管理员**　用户管理、全局数据统计、分类管理、文化知识管理、公告管理。

#### 核心功能

**用户管理模块**

- **注册**　账号、密码、角色选择（消费者/商家）。
- **个人信息**　修改昵称、头像（图片上传）、手机号、邮箱。
- **收货地址**　增删改查、设置默认地址。

**商品管理模块**

- **商品列表**　分类筛选、关键词搜索、价格排序、分页展示。
- **商品详情**　展示名称、价格、材质、图案、产地、库存、商品图片、描述。
- **商品发布（商家）**　上传商品信息及图片。
- **商品管理（商家/管理员）**　上下架、编辑、删除。

**购物车模块**

- **添加商品**　从商品详情页添加到购物车。
- **管理购物车**　修改数量、删除商品、全选/取消。
- **结算**　选择商品进行结算下单。

**订单管理模块**

- **下单**　选择收货地址、填写备注、创建订单。
- **订单状态**　待付款→已付款→已发货→已完成/已取消。
- **订单列表**　按状态筛选、分页展示。

**评价系统**

- **发表评价**　星级评分、文字评价、图片上传。
- **查看评价**　商品详情页展示评价列表。

**藏毯文化知识模块**

- **文化列表**　分类展示（历史/工艺/纹样/产地）。
- **管理员**　文化文章的增删改查。

**后台管理系统**

- 销售额趋势折线图（近7天/30天）。
- **用户管理**　用户列表、状态启停、角色管理。
- **分类管理**　商品分类增删改查。
- **文化管理**　文化文章增删改查。
- **公告管理**　平台公告增删改查。

**文件上传**

图片上传组件，支持预览、删除。支持头像、商品图片、评价图片上传。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　商品名称 / 分类ID / 材质 / 图案风格 / 产地 / 价格 / 库存 / 商品描述。

- **展示列**　订单编号 / 用户ID / 商家ID（同商家拆单后冗余） / 订单总额 / 状态：0-待付款 1-已付款 2-已发货 3-已完成 4-已取消 / 收货地址快照(JSON) / 备注 / 快递公司。

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。

- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:07](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/01.jpg)
[![演示视频 00:14](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/02.jpg)

[![演示视频 00:16](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/03.jpg)
[![演示视频 00:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/04.jpg)

[![演示视频 00:35](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/05.jpg)
[![演示视频 00:37](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/06.jpg)

[![用户注册界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/07.jpg)
[![地址管理页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/08.jpg)

[![订单确认页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/09.jpg)
[![订单列表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-193/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-193」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
