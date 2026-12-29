# MiniMall — 仿早期淘宝的全栈电商系统

一个 C2C 电商市场：买家浏览商品、购物车、下单支付；卖家开店、上架商品、管理订单。

## 技术栈
- **前端**：Vue3 + Vite + Pinia + Element Plus
- **后端**：Spring Boot 4 + MyBatis + MySQL 8.4 + Redis 8.12
- **认证**：JWT + Spring 拦截器
- **部署**：Docker Compose + Nginx

## 项目结构
\`\`\`
minimall/
├── backend/      Spring Boot 后端
├── frontend/     Vue3 前端
├── sql/          数据库脚本 + 测试数据
├── docs/         项目文档
└── docker-compose.yml
\`\`\`

## 功能
- [ ] 用户注册/登录（JWT）
- [ ] 商品浏览/搜索/分类筛选
- [ ] 购物车管理
- [ ] 订单流程（下单→支付→发货→收货）
- [ ] 店铺管理（卖家）
- [ ] 商品评价
