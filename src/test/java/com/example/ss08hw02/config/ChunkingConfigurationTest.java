package com.example.ss08hw02.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class ChunkingConfigurationTest {

    @Test
    void registersBothTextSplitterBeansInSpringContext() {
        try (var context = new AnnotationConfigApplicationContext(ChunkingConfiguration.class)) {
            TextSplitter refund = context.getBean("refundProcedureTextSplitter", TextSplitter.class);
            TextSplitter loyalty = context.getBean("loyaltyPolicyTextSplitter", TextSplitter.class);

            assertThat(refund).isInstanceOf(TokenTextSplitter.class);
            assertThat(loyalty).isInstanceOf(MarkdownHeaderTextSplitter.class);
            assertThat(context.getBeansOfType(TextSplitter.class)).hasSize(2);

            System.out.printf("SPRING-CONTEXT OK: refundProcedureTextSplitter -> %s%n",
                    refund.getClass().getSimpleName());
            System.out.printf("SPRING-CONTEXT OK: loyaltyPolicyTextSplitter -> %s%n",
                    loyalty.getClass().getSimpleName());
            System.out.printf("SPRING-CONTEXT OK: TextSplitter bean count = %d%n",
                    context.getBeansOfType(TextSplitter.class).size());
        }
    }

    @Test
    void repeatsParentHeaderToPreserveArticleContext() {
        String markdown = """
                # Chương I - Hạng thành viên
                ## Điều 1 - Điều kiện
                Khách hàng đạt 1.000 điểm được nâng hạng.
                ## Điều 2 - Thời hạn
                Hạng có hiệu lực trong 12 tháng.
                """;

        TextSplitter splitter = new MarkdownHeaderTextSplitter();
        List<Document> chunks = splitter.split(Document.builder().text(markdown).build());

        assertThat(chunks).hasSize(2);
        assertThat(chunks.get(0).getText())
                .contains("# Chương I - Hạng thành viên", "## Điều 1 - Điều kiện");
        assertThat(chunks.get(1).getText())
                .contains("# Chương I - Hạng thành viên", "## Điều 2 - Thời hạn");
    }

    @Test
    void tokenStrategyCutsTypeAOnlyBetweenStepLines() {
        String detail = " Kiểm tra yêu cầu, đối chiếu giao dịch và ghi nhận kết quả vào CRM.".repeat(3);
        StringBuilder procedure = new StringBuilder();
        for (int step = 1; step <= 20; step++) {
            procedure.append("Bước ").append(step).append(':').append(detail).append('\n');
        }

        TextSplitter splitter = new ChunkingConfiguration().refundProcedureTextSplitter();
        List<Document> chunks = splitter.split(Document.builder().text(procedure.toString()).build());

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.getText()).startsWith("Bước "));
    }
}
