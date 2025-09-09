package com.envision.qualityreport.entity;

import com.envision.qualityreport.exception.ParamCheckException;
import com.envision.qualityreport.utils.ParamCheckUtil;
import lombok.Getter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.envision.qualityreport.enums.RespCodeEnum.ILLEGAL_ARGUMENT;
import static com.envision.qualityreport.utils.EnvUtil.getI18NMessage;

/**
 * ExcelExportBean
 *
 * @author yangkang
 * @date 2019/9/29
 */
@Getter
public class ExcelExportBean extends FileExportBean {
    private String[] fieldCols;
    private String[] headerCols;
    private List<HashMap<String, Object>> dataList;

    /**
     * 表格、CSV 数据类
     * @param params
     * @param dataList
     * @param fileNameKey
     */
    public ExcelExportBean(Map params, List<HashMap<String, Object>> dataList, String fileNameKey){
        super(((String)params.get("save_type")).trim(), fileNameKey, null);
        ParamCheckUtil.notEmpty(params.get("field_cols"), "EXPHINT.FIELD_COLS_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("header_cols"), "EXPHINT.HEADER_COLS_NOTNULL");
        fieldCols = ((String)params.get("field_cols")).split(",");
        headerCols = ((String)params.get("header_cols")).split(",");
        if (fieldCols.length != headerCols.length)
            throw new ParamCheckException(ILLEGAL_ARGUMENT, "EXPHINT.HEADER_FIELD_SAMESIZE");
        this.dataList = dataList;
    }
}
