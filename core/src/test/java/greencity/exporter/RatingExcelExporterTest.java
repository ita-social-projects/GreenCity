package greencity.exporter;

import greencity.dto.ratingstatistics.RatingPointsDto;
import greencity.dto.ratingstatistics.RatingStatisticsDto;
import greencity.dto.user.UserVO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RatingExcelExporterTest {
    private final RatingExcelExporter exporter = new RatingExcelExporter();

    private static RatingStatisticsDto ratingStatisticsDto() {
        return RatingStatisticsDto.builder()
            .id(10L)
            .createDate(ZonedDateTime.parse("2026-12-01T10:15:30+02:00[Europe/Kiev]"))
            .ratingPoints(RatingPointsDto.builder().id(1L).name("CREATE_NEWS").points(20).build())
            .pointsChanged(20f)
            .rating(120f)
            .user(UserVO.builder().id(7L).email("user@greencity.ua").build())
            .build();
    }

    private static XSSFSheet export(RatingExcelExporter exporter, List<RatingStatisticsDto> data) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        exporter.export(outputStream, data);
        XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(outputStream.toByteArray()));
        return workbook.getSheet("Rating");
    }

    @Test
    void exportWritesHeaderRowTest() throws IOException {
        XSSFSheet sheet = export(exporter, Collections.emptyList());

        assertNotNull(sheet);
        Row header = sheet.getRow(0);
        List<String> expected =
            List.of("Id", "Event", "Date", "UserId", "User email", "Points changed", "Current rating");
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i), header.getCell(i).getStringCellValue());
        }
        assertEquals(0, sheet.getLastRowNum());
    }

    @Test
    void exportWritesOneRowPerDtoTest() throws IOException {
        RatingStatisticsDto dto = ratingStatisticsDto();

        XSSFSheet sheet = export(exporter, List.of(dto, dto, dto));

        assertEquals(3, sheet.getLastRowNum());
    }

    @Test
    void exportWritesDtoValuesTest() throws IOException {
        RatingStatisticsDto dto = ratingStatisticsDto();

        Row row = export(exporter, List.of(dto)).getRow(1);

        assertEquals("10", row.getCell(0).getStringCellValue());
        assertEquals("CREATE_NEWS", row.getCell(1).getStringCellValue());
        assertEquals(dto.getCreateDate().toString(), row.getCell(2).getStringCellValue());
        assertEquals("7", row.getCell(3).getStringCellValue());
        assertEquals("user@greencity.ua", row.getCell(4).getStringCellValue());
        assertEquals("20.0", row.getCell(5).getStringCellValue());
        assertEquals("120.0", row.getCell(6).getStringCellValue());
    }
}
