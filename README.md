# spring_ai_commissioner
Spring AIを使ったMCP、RAGの実装です。VectorDBに格納されたルールや規程をRAG、MCPで利用するためのプログラム。
問い合わせに関連する文章を検索しプロンプトに回答します。

![Java](https://img.shields.io/badge/Java:21-Langage-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot:4.x-Framework-6DB33F?logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring%20AI:2.x-Framework-6DB33F?logo=spring&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build%20Tool-C71A36?logo=apache-maven&logoColor=white)

## 公開の背景
[JJUG CCC Fall 2026](https://jjug.doorkeeper.jp/events/199505)のセッション「Javaエンジニアが理解するMCP」の説明用プログラムです。

## 概要
RAG、MCPをSpring AIを使って実装したサンプルです。VectorDBに格納されたルールや規程を利用して、プロンプトに対して回答を生成します。
規定などの文書を格納したVector databaseを用意して動かしてください。  
参考資料 https://speakerdeck.com/greenflagproject/java-enjinia-ga-rikai-suru-mcp


## RAG
BaseballAiControllerの`/rag`エンドポイントにアクセスすることで、RAGを利用した回答を生成できます。VectorDBに格納されたルールや規程を参照し、プロンプトに対して適切な回答を返します。
メインの処理は`BaseballRagService`クラスの`ask`メソッドにSpring AIのChatClientとAdvisorを使ってRAGの仕組みを実装しています。

## MCP
`BaseballMcpService`クラスの`getBaseballRules`メソッドをMCPのtoolとして提供します。
RAG同様、関連文書を検索します。
関連文書の実装は、Spring AIのVectorStore機能を使って実装しています。
