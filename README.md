- # 聘极（PinJi）招聘网站

  ## 简介

  聘极（PinJi）招聘网站是一个高效、精准、透明的现代化招聘平台，旨在优化传统招聘流程，解决企业招聘效率低下、人才筛选困难以及求职者岗位信息不透明等问题。项目通过技术手段实现企业和求职者的精准对接，为企业提供便捷的岗位管理和简历筛选工具，为求职者提供透明的岗位信息和顺畅的求职体验，构建良性循环的招聘生态系统。

  本项目由四川大学软件学院2025年暑期实训小组“PinJi”开发。

  ## 功能特点

  - 求职者功能：
    - **岗位搜索与浏览**：支持按关键词、地区、薪资范围、企业类型等多维度筛选，展示卡片式岗位列表，支持分页加载和无限滚动。
    - **简历管理**：提供多套专业简历模板，支持在线编辑和实时预览，涵盖个人信息、教育经历、工作经验、技能等模块。
    - **简历投递**：一键投递简历，支持添加个性化求职信，记录投递历史并跟踪状态。
    - **个人中心**：管理账户信息、查看投递记录、设置求职偏好、接收系统通知。
  - 企业功能：
    - **岗位发布与管理**：企业可发布、编辑、删除招聘岗位，包含岗位描述、任职要求、薪资待遇等信息。
    - **简历筛选**：查看投递简历，支持按投递时间、匹配度排序，标记和分类候选人。
    - **企业认证**：提供安全的认证机制，保护企业数据安全。
  - 管理员功能：
    - **用户管理**：查看、删除用户账户，确保平台用户质量。
    - **岗位监督**：审核岗位内容的合规性，删除违规信息。
    - **数据统计**：提供用户活跃度、岗位发布量、简历投递成功率等数据分析。

  ## 安装

  1. 克隆仓库：

     ```bash
     git clone https://codehub.devcloud.cn-north-4.huaweicloud.com/df522f01afac43d6b55fdc4a84f518ce/PinJi.git
     ```

  2. 进入项目目录：

     ```bash
     cd pinji-recruitment
     ```

  3. 安装后端依赖：

     - 确保安装 Java 11+ 和 Maven。

     ```bash
     mvn install
     ```

  4. 安装前端依赖：

     - 确保安装 Node.js 14+ 和 npm。

     ```bash
     cd frontend
     npm install
     ```

  5. 配置环境变量：

     - 复制 ``backend/.env.example``文件为 ``backend/.env``，填写数据库连接信息：

       ```
       DB_URL=jdbc:mysql://localhost:3306/pinji
       DB_USERNAME=your_username
       DB_PASSWORD=your_password
       ```

  6. 启动数据库：

     - 安装 MySQL 8.0，导入项目提供的 SQL 文件（位于 ``backend/database/schema.sql``）：

       ```bash
       mysql -u your_username -p pinji < schema.sql
       ```

  7. 启动后端：

     - 使用 Apache Tomcat 11.0 部署后端服务：

       ```bash
       mvn tomcat7:run
       ```

  8. 启动前端：

     ```bash
     cd frontend
     npm run serve
     ```

  ## 使用方法

  1. 访问网站：
     - 打开浏览器，访问 `http://localhost:8080`（后端默认端口）或 `http://localhost:3000`（前端开发模式端口）。
  2. 求职者操作：
     - 注册/登录账户，浏览岗位列表，使用筛选功能查找心仪岗位。
     - 在个人中心创建或编辑简历，选择模板并实时预览。
     - 投递简历并跟踪投递状态。
  3. 企业操作：
     - 注册/登录企业账户，通过认证后发布岗位。
     - 查看投递简历，筛选候选人。
  4. 管理员操作：
     - 登录管理员账户，访问后台管理界面，管理用户和岗位，查看数据统计。

  ## 依赖

  - 后端：
    - Java 11+
    - Apache Tomcat 9.0
    - MySQL 8.0
    - Maven
    - JDBC
  - 前端：
    - Node.js 14+
    - Vue.js 3.x
    - Axios
    - Vue Router
  - 运行环境：
    - 客户端：Windows 10/11、macOS Big Sur+、Linux（主流发行版）
    - 浏览器：Chrome 90+、Firefox 88+、Safari 14+、Edge 90+
    - 服务器：Windows Server 2019+、Linux CentOS 7+ 或 Ubuntu 18.04+
  
  ## 贡献
  
  欢迎为项目贡献代码或提出建议！请按照以下步骤操作：
  
  1. Fork 本仓库。
  
  2. 创建功能分支：
  
     ```bash
     git checkout -b feature/your-feature
     ```
  
  3. 提交更改：
  
     ```bash
     git commit -m 'Add your feature'
     ```
  
  4. 推送分支：
  
     ```bash
     git push origin feature/your-feature
     ```
  
  5. 提交 Pull Request。
  
  请确保代码符合项目编码规范，并附带必要的测试用例。
  
  ## 许可证
  
  本项目基于 [MIT 许可证](https://grok.com/chat/LICENSE) 发布，详情请查看 LICENSE 文件。
  
  ## 联系方式
  
  - **邮箱**：[1871379210@qq.com](mailto:pinji_team@example.com)
  - **GitHub Issues**：https://github.com/IsAlPhA77/pinji-recruitment/issues
  - 团队成员：
    - 陈城（项目经理）
    - 马子恒（后端架构师）
    - 彭程（前端技术负责人）
    - 黄星宇（后端开发工程师）
    - 吴宇杰（前端开发工程师）

  ## 致谢

  感谢四川大学软件学院提供实训机会，特别感谢指导教师郑羽老师的悉心指导和支持。感谢团队成员的协作与努力，以及所有提供测试反馈的同学和老师。