## 头像修改与显示功能说明

### 目录与文件命名
- 本地头像目录：`Context.getFilesDir()/avatars/`
- 文件命名：`{userId}_{timestamp}.jpg`
- 相机临时文件：`Context.getCacheDir()/avatars_tmp/`

### 后端字段约定
- 上传接口：`POST /user/avatar`（multipart，字段名 `file`）
- 期望上传返回字段（任意一个即可）：
  - `avatar_path`
  - `avatarPath`
  - `filePath`
- 更新用户信息：`PUT /user/profile`，携带 `avatarPath`（服务器可按需映射）

### 本地缓存与回退策略
- 本地缓存（SecurePreferences）：
  - `avatar_local_path`：压缩后头像的本地绝对路径
  - `avatar_remote_path`：服务器返回的相对路径
  - `avatar_uri`：用于加载的完整 URL（优先网络地址）
- 加载优先级：
  1. 本地文件存在：加载本地文件
  2. 否则加载 `avatar_uri`（网络 URL）
  3. 否则显示默认头像

### 权限策略（Android 6.0+）
- 拍照：
  - `CAMERA`
  - Android 9 及以下：`WRITE_EXTERNAL_STORAGE`（仅用于兼容旧机型权限模型）
- 相册：
  - Android 13+：`READ_MEDIA_IMAGES`
  - Android 12 及以下：`READ_EXTERNAL_STORAGE`

### 压缩策略
- 目标尺寸：`256x256`（中心裁剪）
- 输出格式：JPEG
- 初始质量：80%
- 限制：`<= 300KB`，超过则逐步降低 JPEG 质量（最低 30）

### 失败与重试
- 常见失败：
  - 权限拒绝：提示并停止流程
  - 文件解码/写入失败：提示“头像处理失败”
  - 网络超时/服务端失败：提示“网络超时，请重试/更新用户信息失败”
- 重试：
  - 头像编辑页提供“重试”按钮，复用上一次选择的图片源

