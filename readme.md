# 仓库入库出库管理系统

## 项目简介

本系统是一个完整的仓库物资库存管理系统，实现了物资档案管理、入库单管理、出库单管理、库存查询和库存流水等功能。系统采用 Spring Boot + Vue3 技术栈开发，数据库使用 H2 内存数据库。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.3.2
- **数据库**: H2 (内存模式)
- **构建工具**: Maven
- **JDK**: 1.8+

### 前端
- **框架**: Vue 3.4
- **UI 组件库**: Element Plus 2.4
- **路由**: Vue Router 4
- **HTTP 客户端**: Axios
- **构建工具**: Vite 5

## 核心流程

### 1. 物资档案管理
- 支持物资的新增、编辑、删除
- 物资编码唯一，不能重复
- 库存数量不能手工修改，只能通过出入库自动变化
- 有库存的物资不能删除

### 2. 入库单流程
1. 创建入库单（草稿状态），可编辑、删除
2. 添加入库明细，选择物资自动带出名称、规格、单位
3. 确认入库：
   - 增加对应物资库存
   - 生成库存流水记录
   - 单据状态变为"已完成"
   - 已完成单据不允许修改和删除

### 3. 出库单流程
1. 创建出库单（草稿状态），可编辑、删除
2. 添加出库明细，选择物资自动带出名称、规格、单位（显示当前库存）
3. 确认出库：
   - 校验库存是否充足
   - 库存不足时禁止出库并提示
   - 库存充足时扣减库存
   - 生成库存流水记录
   - 单据状态变为"已完成"
   - 已完成单据不允许修改和删除

### 4. 库存查询
- 展示所有物资的当前库存
- 库存低于10时红色预警显示

### 5. 库存流水
- 记录每次库存变化
- 包含变动前后库存、业务类型、业务单号
- 只能查看，不能新增、修改、删除

## 主要目录结构

```
house-join-out-manage/
├── backend/                    # 后端项目
│   ├── src/main/java/com/warehouse/
│   │   ├── WarehouseApplication.java    # 启动类
│   │   ├── common/             # 通用类（Result）
│   │   ├── config/             # 配置类（CORS、自动填充）
│   │   ├── controller/         # 控制层
│   │   │   ├── MaterialController.java
│   │   │   ├── InboundOrderController.java
│   │   │   ├── OutboundOrderController.java
│   │   │   ├── InventoryController.java
│   │   │   └── InventoryFlowController.java
│   │   ├── dto/                # 请求 DTO
│   │   ├── vo/                 # 响应 VO
│   │   ├── entity/             # 实体类
│   │   ├── enums/              # 枚举类
│   │   ├── exception/          # 异常处理
│   │   ├── mapper/             # Mapper 接口
│   │   └── service/            # 业务逻辑层
│   │       ├── MaterialService.java
│   │       ├── InboundOrderService.java
│   │       ├── OutboundOrderService.java
│   │       └── InventoryFlowService.java
│   └── src/main/resources/
│       ├── application.yml     # 配置文件
│       └── db/
│           ├── schema.sql      # 数据库建表脚本
│           └── data.sql        # 初始化数据
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/                # API 封装
│   │   ├── assets/             # 静态资源
│   │   ├── router/             # 路由配置
│   │   ├── views/              # 页面组件
│   │   │   ├── Material.vue
│   │   │   ├── InboundOrder.vue
│   │   │   ├── OutboundOrder.vue
│   │   │   ├── Inventory.vue
│   │   │   └── InventoryFlow.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## 关键代码模块

### 1. 并发扣减控制 (OutboundOrderService.confirm)
```java
// 1. 按物资编码排序，避免死锁
Collections.sort(materialCodes);

// 2. 数据库行级锁（SELECT ... FOR UPDATE）
Material material = materialMapper.selectByCodeForUpdate(materialCode);

// 3. 库存校验
if (material.getStockQuantity() < totalQuantity) {
    throw new BusinessException("物资库存不足");
}

// 4. 原子性扣减（数据库层面校验）
int updateCount = materialMapper.decreaseStock(material.getId(), totalQuantity);
if (updateCount == 0) {
    throw new BusinessException("物资库存不足");
}
```

### 2. 事务处理
- 所有确认操作使用 `@Transactional(rollbackFor = Exception.class)`
- 入库/出库确认时，库存更新、单据状态更新、流水生成同时成功或失败

### 3. 库存流水
- 流水自动生成，用户无法修改
- 记录变动前后库存，完整追溯库存变化
- 关联业务单号，可反向追溯

## 启动说明

### 后端启动命令
```bash
cd backend
mvn clean package
java -jar target/warehouse-manage-1.0.0.jar
```

或者使用 Maven 直接运行：
```bash
cd backend
mvn spring-boot:run
```

### 前端启动命令
```bash
cd frontend
npm install
npm run dev
```

### 访问地址

| 项目 | 地址 | 说明 |
|------|------|------|
| 前端页面 | http://localhost:3000 | 仓库管理系统界面 |
| 后端接口 | http://localhost:8080/api | API 接口基础路径 |
| H2 控制台 | http://localhost:8080/api/h2-console | H2 数据库控制台 |

### H2 控制台配置
- JDBC URL: `jdbc:h2:mem:warehouse`
- 用户名: `sa`
- 密码: （空）

## 接口地址

### 物资档案接口
- `GET /api/material/list` - 物资列表
- `GET /api/material/{id}` - 物资详情
- `POST /api/material` - 新增物资
- `PUT /api/material` - 修改物资
- `DELETE /api/material/{id}` - 删除物资

### 入库单接口
- `GET /api/inbound-order/list` - 入库单列表
- `GET /api/inbound-order/{id}` - 入库单详情
- `POST /api/inbound-order` - 新增入库单
- `PUT /api/inbound-order` - 修改入库单
- `DELETE /api/inbound-order/{id}` - 删除入库单
- `POST /api/inbound-order/confirm/{id}` - 确认入库

### 出库单接口
- `GET /api/outbound-order/list` - 出库单列表
- `GET /api/outbound-order/{id}` - 出库单详情
- `POST /api/outbound-order` - 新增出库单
- `PUT /api/outbound-order` - 修改出库单
- `DELETE /api/outbound-order/{id}` - 删除出库单
- `POST /api/outbound-order/confirm/{id}` - 确认出库

### 库存接口
- `GET /api/inventory/list` - 库存列表

### 库存流水接口
- `GET /api/inventory-flow/list` - 库存流水列表

## 角色切换说明

本系统为演示系统，未实现复杂的权限管理。当前所有操作使用模拟的"操作人"字段。如果需要模拟不同角色，可以：

1. **修改操作人**：在创建/编辑出入库单时，在"操作人"字段输入不同的名称来模拟不同用户
2. **扩展权限系统**：如需正式权限管理，可集成 Spring Security + JWT，在后端增加用户、角色、权限表，并在 Controller 层增加权限校验

## 验收标准验证

- [x] 入库后库存增加并记录流水
- [x] 出库后库存减少并记录流水
- [x] 库存不足时出库失败且库存不变
- [x] 已完成单据不可修改删除
- [x] 流水不可手工修改删除
- [x] 并发出库不会导致负库存（数据库行级锁 + 原子更新）

## 初始化数据

系统启动时会自动初始化以下物资数据：

| 物资编码 | 物资名称 | 规格型号 | 单位 | 初始库存 |
|----------|----------|----------|------|----------|
| MAT001 | 笔记本电脑 | ThinkPad X1 Carbon | 台 | 10 |
| MAT002 | 显示器 | 27英寸 4K | 台 | 20 |
| MAT003 | 键盘 | 机械键盘 | 个 | 50 |
| MAT004 | 鼠标 | 无线鼠标 | 个 | 100 |
| MAT005 | 打印纸 | A4 70g | 包 | 200 |
