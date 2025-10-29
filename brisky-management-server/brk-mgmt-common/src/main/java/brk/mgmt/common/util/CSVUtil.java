package brk.mgmt.common.util;

import lombok.experimental.UtilityClass;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

@UtilityClass
public class CSVUtil {
    public final String CSV_TYPE = "text/csv";

    public boolean hasCSVFormat(MultipartFile file) {
        return CSV_TYPE.equals(file.getContentType());
    }

    public <T> List<T> readCSV(InputStream is, List<String> headers,
                               Function<Iterable<CSVRecord>, List<T>> listBuilder) throws IOException {
        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             CSVParser csvParser = CSVFormat.Builder.create()
                     .setHeader(headers.toArray(new String[0]))
                     .setSkipHeaderRecord(!headers.isEmpty())
                     .setTrim(true)
                     .build().parse(fileReader)) {
            Iterable<CSVRecord> csvRecords = csvParser.getRecords();
            return listBuilder.apply(csvRecords);
        }
    }
}
