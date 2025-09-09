package com.envision.qualityreport.utils;

import com.envision.qualityreport.entity.PageBean;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.envision.qualityreport.enums.ConstantEnum.DEFAULT_PAGE_SIZE;

/**
 * PageUtil
 *
 * @author yangkang
 * @date 2019/7/23
 */
public class PageUtil {

    /**
     * 设置分页参数: 如果有导出选项, 或者页码为空, 则查全部数据
     * @param params
     */
    public static void setPageParam(Map params) {
        if (StringUtils.isEmpty(params.get("save_type"))
                && !StringUtils.isEmpty(params.get("page_num"))) {
            int pageNum = Integer.parseInt((String) params.get("page_num"));
            int pageSize = Integer.parseInt(StringUtils.isEmpty(params.get("page_size")) ? DEFAULT_PAGE_SIZE.getValue() : (String) params.get("page_size"));
            // 应前端要求，开启 pageNum 越界自动调整
            PageHelper.startPage(pageNum, pageSize, true, true, null);
        }
    }

    /**
     * 每条记录添加行号
     * @param params
     * @param qryList
     */
    public static void appendRowNo(Map params, List<HashMap<String, Object>> qryList) {
        if (!CollectionUtils.isEmpty(qryList)){
            // 因为开启了越界自动调整，原始的行号计算方法可能出现异常，换另一种方法
//            if (StringUtils.isEmpty(params.get("save_type"))
//                    && !StringUtils.isEmpty(params.get("page_num"))) {
//                int pageNum = Integer.parseInt((String) params.get("page_num"));
//                int pageSize = Integer.parseInt(StringUtils.isEmpty(params.get("page_size")) ? DEFAULT_PAGE_SIZE.getValue() : (String) params.get("page_size"));
//                int startRowNum = (pageNum - 1)*pageSize + 1;
//                for (HashMap qryEach: qryList)
//                    qryEach.put("row_no", startRowNum++);
//            }else{
//                int startRowNum = 1;
//                for (HashMap qryEach: qryList)
//                    qryEach.put("row_no", startRowNum++);
//            }

            if (qryList instanceof Page){
                Page page = (Page) qryList;
                int pageNum = page.getPageNum();
                int pageSize = page.getPageSize();
                int startRowNum = (pageNum - 1)*pageSize + 1;
                for (HashMap qryEach: qryList)
                    qryEach.put("row_no", startRowNum++);
            }else{
                int startRowNum = 1;
                for (HashMap qryEach: qryList)
                    qryEach.put("row_no", startRowNum++);
            }
        }
    }

    /**
     * 分页包装
     * @param qryList
     * @return
     */
    public static PageBean wrapPageBean(List<?> qryList) {
        PageInfo pageInfo=new PageInfo(qryList);
        return new PageBean(pageInfo.getTotal(), pageInfo.getPages(), pageInfo.getPageNum(), pageInfo.getList());
    }
}
