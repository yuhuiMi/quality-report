package com.envision.qualityreport.utils.io;

import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.metadata.Sheet;
import com.alibaba.excel.metadata.Table;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.envision.qualityreport.entity.ExcelExportBean;
import lombok.AllArgsConstructor;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * ExcelIE
 *
 * @author yangkang
 * @date 2019/7/25
 */
@AllArgsConstructor
public class ExcelIE implements FileIE {

    private ExcelExportBean excelExportBean;

    /**
     * 简单数据模型的导出
     * @param out
     */
    @Override
    public void exportFile(OutputStream out) {
        List<HashMap<String, Object>> dataList = excelExportBean.getDataList();
        String[] headerColumns = excelExportBean.getHeaderCols();
        String[] fieldColumns = excelExportBean.getFieldCols();

        ExcelWriter excelWriter = new ExcelWriter(out, ExcelTypeEnum.XLS);

        Sheet sheet = new Sheet(1, 0);
        sheet.setSheetName("Report1");

        Table table = new Table(1);

        // 生成标题
        List<List<String>> titles = new ArrayList<List<String>>();
        for (String headerColumn: headerColumns){
            titles.add(Arrays.asList(headerColumn.trim()));
        }
        table.setHead(titles);

        // 生成数据
        List<List<Object>> handledList = new ArrayList<>();
        for (HashMap<String, Object> eachData : dataList){
            List<Object> row = new ArrayList<>();
            for (String fieldColumn: fieldColumns){
               String  o = eachData.get(fieldColumn.trim()) == null ? "" :  eachData.get(fieldColumn.trim()).toString();
               row.add(isNumeric(o) ? Double.parseDouble(o) : o);
            }
            handledList.add(row);
        }
        excelWriter.write1(handledList, sheet, table);
        excelWriter.finish();
    }

    @Override
    public void exportFile() {
    }

    @Override
    public List<String[]> importFile(InputStream in, String encoding) {
        return null;
    }

    private static boolean isNumeric(String str){
        return str != null && str.matches("-?\\d+(\\.\\d+)?");
    }

}
