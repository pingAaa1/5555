请作为全栈安全专家，阅读以下安全漏洞与修复需求，按照模块逐一对该 Spring Boot 后端项目进行代码重构与安全加固。修改完毕后，请确保系统能正常编译运行。

## 模块一：密码加密与认证升级 (Password Storage Security)

**当前漏洞**：`UsersController` 中处理用户注册、管理员添加和密码修改时，均将密码**明文存储**。`LoginController` 也是明文对比。项目里的 `MD5.java` 属于无盐 MD5，安全性极低。 **执行任务**：

1. **引入强加密机制**：废弃 `MD5.java`。引入 Spring Security 的 `BCryptPasswordEncoder` 工具类，或者直接手写一个基于 `BCrypt` /带随机盐的 `SHA-256` 加密工具类（推荐使用 BCrypt）。
2. **重构用户相关接口**：在 `UsersController.java` 中的 `insertUsers`、`register`、`updateUsers` 和可能的 `editpwd` 方法中，在实体类存入数据库前，使用 BCrypt 对 `password` 字段进行 Hash 处理。
3. **重构登录接口**：在 `LoginController.java` 的 `login` 方法中，获取到数据库中用户的 Hash 密码后，不要使用 `.equals()` 对比，必须使用 `BCryptPasswordEncoder.matches(前端密码, 数据库Hash密码)` 进行安全比对。

## 模块二：任意文件上传漏洞防御 (Unrestricted File Upload)

**当前漏洞**：`AjaxUploadController.java` 的 `upload.action` 仅通过 `lastIndexOf(".")` 截取后缀并重新组合文件名，完全没有限制后缀名类型。攻击者可上传 `.jsp` 等脚本文件执行 WebShell。且文件保存在 Web 目录 `getRealPath("/")` 中，极易被直接访问执行。 **执行任务**：

1. **扩展名白名单校验**：在 `upload` 方法中，必须加入严格的后缀白名单验证，例如：`List<String> allowedExt = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");`，如果不在此白名单内，立刻返回 `{"success": false, "message": "不支持的文件类型"}`。
2. **MIME 类型双重校验**：通过 `file.getContentType()` 校验上传文件的 MIME，防止攻击者伪造后缀。
3. **文件名随机化**：将当前的时间戳命名法改为 `UUID.randomUUID().toString() + "." + type`，防止被枚举。
4. **绝对路径隔离**（可选但强烈建议）：将上传路径 `path` 从 `getRealPath` 移出，统一读取 `application.properties` 中配置的本地物理绝对路径（如 `D:/upfiles` 或 `/data/upfiles`），并在 Spring Boot 中配置虚拟路径映射（`addResourceHandlers`）。

## 模块三：全局跨域与 CSRF 防护 (CORS Policy Restriction)

**当前漏洞**：各 Controller 上直接使用了裸的 `@CrossOrigin` 注解（未限制 origins），存在跨域资源滥用及 CSRF（跨站请求伪造）风险。 **执行任务**：

1. 删除 `UsersController`、`LoginController`、`AjaxUploadController`、`AiChatController` 类名上的 `@CrossOrigin` 注解。
2. 新建一个 `WebConfig.java` 实现 `WebMvcConfigurer` 接口，重写 `addCorsMappings` 方法，配置全局 CORS：
   - 移除 `allowedOrigins("*")`
   - 改为 `allowedOriginPatterns("http://localhost:*", "http://您的生产前端域名")`
   - 配置 `allowCredentials(true)` 和特定的 Methods（GET, POST, PUT, DELETE）。

## 模块四：垂直越权与接口鉴权 (Broken Access Control)

**当前漏洞**：像 `approveUser.action` (审核用户)、`deleteUsers.action` (删除用户)、`getAllUsers` 等明显属于管理员的敏感接口，缺乏身份与角色校验，攻击者只要知道 URL 就能强行访问执行。 **执行任务**：

1. **引入 Token 机制**：如果系统尚未整合 Shiro/Spring Security，需实现简单的 JWT (JSON Web Token) 机制，在 `LoginController` 登录成功后返回 Token。
2. **统一拦截器拦截**：编写一个 `AuthInterceptor` 拦截器，除 `/login/**` 和 `/ajaxupload/**` 等公开接口外，其余接口必须验证请求 Header 中的 Token。
3. **角色校验**：对于 `UsersController.java` 中的管理接口（如删除、审核等），在方法内或通过自定义注解增加当前用户的 `userType` 判断。若非 `admin`，则拦截并返回 "403 Forbidden 越权访问"。

## 模块五：入参绑定与 SQL 注入加固 (Input Validation & SQLi)

**当前漏洞**：`UsersController` 里面很多接口（如 `insertUsers`）直接接收 `@RequestBody String jsonStr` 然后手动 `JSONObject.parseObject` 取值，缺少安全参数校验。模糊查询容易出现 SQL 注入。 **执行任务**：

1. **参数绑定替换**：将手动取值替换为 `@RequestBody Users users` 实体类映射接收，并在关键字段加上 `@NotBlank`, `@Size` 等 Validation 注解防止超长字符导致拒绝服务。
2. **SQL注入排查**：检查 `users.xml` 等所有的 MyBatis Mapper 文件。重点查找包含 `LIKE` 的语句，绝对不能出现 `LIKE '%${username}%'` 的美元符号拼接。如果有，必须统一修改为 MyBatis 安全写法：`LIKE CONCAT('%', #{username}, '%')`。