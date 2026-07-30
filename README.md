# vocabulary-learning

## 项目结构

```text
vocabulary-data    词库数据加载和随机选词
vocabulary-server  后端接口服务
```

## 环境要求

- JDK 17 或更高版本
- Maven

## 构建与启动

在项目根目录构建：

```bash
mvn clean package
```

启动后端服务：

```bash
java -jar vocabulary-server/target/vocabulary-server-1.0.0-SNAPSHOT.jar
```

服务默认地址为 `http://localhost:8080`。

## 测试

```bash
mvn test
```

## 接口文档

参见 [docs/api.md](docs/api.md)。
