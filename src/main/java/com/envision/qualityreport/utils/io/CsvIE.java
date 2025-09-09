package com.envision.qualityreport.utils.io;

import com.univocity.parsers.csv.CsvParser;
import com.univocity.parsers.csv.CsvParserSettings;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;






/**
 * CsvIE
 *
 * @author yangkang
 * @date 2019/8/16
 */
//@AllArgsConstructor
@NoArgsConstructor
public class CsvIE implements FileIE {
    @Override
    public void exportFile(OutputStream out) {

    }

    @Override
    public void exportFile() {
    }

    /**
     * 简单csv文件导入, 第一列为字段名
     * @param in
     * @param encoding
     * @return
     */
    @Override
    public Object importFile(InputStream in, String encoding) {
        CsvParserSettings settings = new CsvParserSettings();
        CsvParser csvParser = new CsvParser(settings);
        List<String[]> all = csvParser.parseAll(in, encoding);
        return all;
    }
}
