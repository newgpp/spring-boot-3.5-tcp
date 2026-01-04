#### 云快充协议文档

点击访问 [云快充1.6协议](https://www.luluchong.top/doc/%E4%BA%91%E5%BF%AB%E5%85%85%E5%B9%B3%E5%8F%B0%E5%8D%8F%E8%AE%AEV1.6%E6%96%B0.pdf)

#### 环境初始化

- 创建docker网络

```shell
docker network create infra-net
```

#### docker构建&启动

```shell
# 构建
docker build -t tcp:1.0 .

# 启动
docker run -d \
  --name tcp \
  --network infra-net \
  -p 10061:10061 \
  -p 10062:10062 \
  tcp:1.0

```


