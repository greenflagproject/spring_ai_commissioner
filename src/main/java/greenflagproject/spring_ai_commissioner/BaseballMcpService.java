package greenflagproject.spring_ai_commissioner;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class BaseballMcpService {
	// loggerインスタンス作成
	private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(BaseballMcpService.class);

	private final VectorStore vectorStore;

	public BaseballMcpService(VectorStore vectorStore) {
		this.vectorStore = vectorStore;
	}

	@McpTool(description = "公認野球規則の条文を返します")	 //・・・([2])
	public String getBaseballRules(
			@McpToolParam(description="公認野球規則のVectorDBを検索するためのキーワードとなる文章",
			required=true) String vectorSearchContext){  //・・・MCPのtoolが呼び出される際に渡されるVectorDB検索キーワード(②)
		logger.info("McpTool[getBaseballRules]に文書検索の依頼が来ました。\n{}\n", vectorSearchContext);

		// 質問のベクトル値作成とベクトル検索条件付与(③)
		SearchRequest searchRequest = SearchRequest.builder()
				.query(vectorSearchContext)			// VectorDBを検索する文をベクトル値にする
				.build();

		// ベクトル検索実行し、検索結果を受け取る・・・(③④)
		List<Document> documents = vectorStore.similaritySearch(searchRequest);

		// 関連する規則が見つからない場合は、固定の回答を作って処理を終了する。
		if (documents.isEmpty()) {
			logger.info("該当する規則を検索できませんでした。");
			return "該当する規則を検索できませんでした。"
					+ "質問の表現を変えて再度お試しください。";
		}

		// 検索結果をLLMに渡す文字列に変換する・・・(⑤)
		String context = documents.stream()
				.map(this::formatDocument)
				.reduce((a, b) -> a + "\n\n---\n\n" + b)
				.orElse("");

		logger.info("検索結果です。\n{}\n", context);
		return context;
	}

	private String formatDocument(Document document) {
		Map<String, Object> metadata = document.getMetadata();

		return """
                セクション: %s
                条項ラベル: %s
                タイトル: %s
                PDFページ: %s
                本文:
                %s
                """.formatted(
				metadataValue(metadata, "section"),
				metadataValue(metadata, "label"),
				metadataValue(metadata, "title"),
				metadataValue(metadata, "pdf_page"),
				document.getText()
		);
	}

	private String metadataValue(
			Map<String, Object> metadata,
			String key) {

		Object value = metadata.get(key);
		return value == null ? "" : value.toString();
	}

	public record Source(
			String section,
			String label,
			String title,
			String pdfPage,
			String printedPageNumber,
			String content) {
	}
}