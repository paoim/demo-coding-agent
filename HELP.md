# Agentic Coding Service using Spring AI 2.0.2


# Getting Started


### Pre-requisites

* Java 21
* Docker Model Runner
* Maven
* Any IDE (IntelliJ)


### How to run:
* Start Docker Model Runner
* Pull model for your App:
```powershell
  docker model pull ai/qwen2.5:3B-Q4_K_M
```
* Build Project:
```
./mvnw clean install -DskipTests
```

* Run App:
```
 ./mvnw spring-boot:run
```

* Check in Browser:
```
http://localhost:8080/api/v1/agent/code/tasks
```

* Need to run with small model if RAM less than 32 GB (I have only 16 DB):
```
powershell

docker model pull ai/devstral-small-2
docker model pull ai/qwen2.5:7B-Q4_K_M
docker model run ai/qwen2.5:7B-Q4_K_M "Say hello in one word"
docker model configure --context-size 16384 ai/qwen2.5:7B-Q4_K_M
docker model run ai/qwen2.5:7B-Q4_K_M "ready"

docker model configure --context-size 8192 ai/qwen2.5:7B-Q4_K_M
docker model configure --context-size 4096 ai/qwen2.5:7B-Q4_K_M
docker model unload ai/qwen2.5:7B-Q4_K_M
```


### Reference Documentation
For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.2.1/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.2.1/maven-plugin/build-image.html)
* [Spring Reactive Web](https://docs.spring.io/spring-boot/4.2.1/reference/web/reactive.html)
* [Mistral AI](https://docs.spring.io/spring-ai/reference/api/chat/mistralai-chat.html)

### Guides
The following guides illustrate how to use some features concretely:

* [Building a Reactive RESTful Web Service](https://spring.io/guides/gs/reactive-rest-service/)
