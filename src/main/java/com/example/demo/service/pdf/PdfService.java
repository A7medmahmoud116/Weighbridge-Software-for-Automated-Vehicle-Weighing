package com.example.demo.service.pdf;

import com.example.demo.dto.TransactionDto;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

@Service
public class PdfService {

    public byte[] generateTransactionPdf(TransactionDto dto) throws Exception {
        // 1. read logo from resources as base64
        String logoDataUri = toBase64Image("images/logo.png");

        // 2. build HTML
        String html = buildHtml(dto, logoDataUri);

        // 3. render to PDF bytes
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        }
    }

    private String buildHtml(TransactionDto dto, String logoDataUri) {
        // Basic CSS
        String css = """
        <style>
          body {
            font-family: sans-serif;
            direction: rtl;
            text-align: right;
            margin: 30px;
            font-size: 14px;
            color: #000;
          }
          .page {
            width: 800px;
            margin: 0 auto;
            position: relative;
          }
          .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;
          }
          .logo {
            width: 90px;
            height: auto;
          }
          .title-box {
            border: 1px solid #000;
            padding: 10px 18px;
            background: #f0f0f0;
            width: 220px;
            text-align: center;
            font-weight: 700;
          }
          .meta {
            margin-top: 10px;
            display: flex;
            justify-content: space-between;
          }
          .meta .left, .meta .right {
            width: 48%;
          }
          table.data {
            width: 100%;
            border-collapse: collapse;
            margin-top: 18px;
          }
          table.data th, table.data td {
            border: 1px solid #000;
            padding: 6px;
            text-align: right;
            vertical-align: middle;
          }
          .stamp {
            position: absolute;
            left: 60px;
            bottom: 90px;
            opacity: 0.18;
            transform: rotate(-10deg);
          }
          .footer-notes {
            margin-top: 20px;
          }
        </style>
        """;

        // Build detail rows
        StringBuilder detailsHtml = new StringBuilder();
        if (dto.getDetailDtos() != null) {
            for (int i = 0; i < dto.getDetailDtos().size(); i++) {
                var d = dto.getDetailDtos().get(i);
                detailsHtml.append("<tr>")
                        .append("<td>").append(i + 1).append("</td>")
                        .append("<td>").append(nullToZero(d.getVehicle().getVehicleCode())).append("</td>")
                        .append("<td>").append(nullToZero(d.getFirstWeight())).append("</td>")
                        .append("<td>").append(nullToZero(d.getSecondWeight())).append("</td>")
                        .append("<td>").append(nullToZero(Math.abs(d.getSecondWeight() - d.getFirstWeight()))).append("</td>")
                        .append("</tr>");
            }
        }

        return """
        <!DOCTYPE html>
        <html lang="ar">
          <head>
            <meta charset="UTF-8"/>
            %s
          </head>
          <body>
            <div class="page">
              <div class="header">
                <div>
                  <img class="logo" src="%s" alt="logo"/>
                </div>
                <div style="flex:1; text-align:center;">
                  <h2 style="margin:0">شركة / جهة</h2>
                  <div>العنوان - وصف إضافي إذا احتجت</div>
                </div>
                <div style="text-align:left;">
                  <div class="title-box">مذكرة وزن</div>
                </div>
              </div>

              <div class="meta">
                <div class="right">
                  <div><strong>رقم:</strong> %s</div>
                  <div><strong>التاريخ:</strong> %s</div>
                </div>
                <div class="left">
                  <div><strong>اسم السائق:</strong> %s</div>
                  <div><strong>نوع الشحنة:</strong> %s</div>
                </div>
              </div>

              <table class="data">
                <thead>
                  <tr>
                    <th>م</th>
                    <th>رقم المركبة</th>
                    <th>الوزن الأول</th>
                    <th>الوزن الثاني</th>
                    <th>الوزن الصافي</th>
                  </tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>

              <div class="footer-notes">
                <div><strong>المجموع (صافي):</strong> %s</div>
                <div><strong>ملاحظات:</strong> %s</div>
              </div>

              <!-- stamp -->
              <img class="stamp" src="%s" width="220" />
            </div>
          </body>
        </html>
        """.formatted(
                css,
                logoDataUri,
                dto.getId() == null ? "" : dto.getId(),
                nowFormatted(),
                dto.getDriverId() == null ? "" : dto.getDriverId(),
                dto.getCargoTypeId() == null ? "" : dto.getCargoTypeId(),
                detailsHtml.toString(),
                dto.getNetWeight() == null ? "0" : dto.getNetWeight(),
                dto.getNotes() == null ? "" : escapeHtml(dto.getNotes()),
                logoDataUri
        );
    }

    private static String nullToZero(Object o) {
        return o == null ? "0" : o.toString();
    }

    private static String nowFormatted() {
        return java.time.LocalDate.now().toString();
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String toBase64Image(String classpath) throws IOException {
        ClassPathResource res = new ClassPathResource(classpath);
        try (InputStream in = res.getInputStream()) {
            byte[] bytes = in.readAllBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/png;base64," + base64;
        }
    }
}
