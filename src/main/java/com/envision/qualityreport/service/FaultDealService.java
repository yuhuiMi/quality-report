package com.envision.qualityreport.service;

import com.envision.qualityreport.entity.GZExportBean;
import com.envision.qualityreport.enums.ExportTypeEnum;
import com.envision.qualityreport.exception.NoNeedLogException;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.FileIEUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.PreDestroy;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

import static com.envision.qualityreport.enums.ConstantInterface.*;
import static com.envision.qualityreport.enums.RespCodeEnum.*;
import static com.envision.qualityreport.utils.PageUtil.appendRowNo;
import static com.envision.qualityreport.utils.PageUtil.setPageParam;

/**
 * FaultDealService
 *
 * @author yangkang
 * @date 2019/9/11
 */
//@Service
@Slf4j
public class FaultDealService {

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

    //存储压缩任务
    private CopyOnWriteArrayList<Long> gzContext = new CopyOnWriteArrayList<>();

    //压缩包临时文件夹路径，设置默认值为空字符串，防止单元测试报错
//    @Value("${download.tmp:}")
    private String tmpDir;

    //线程池
    public static ThreadPoolExecutor threadPoolExecutor = null;
//            = new ThreadPoolExecutor(CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_TIME, TimeUnit.MINUTES, new ArrayBlockingQueue<Runnable>(QUEUE_SIZE), new CustomizableThreadFactory("pool-AsyncCompressThread-"));
//
//    static {
//        threadPoolExecutor.allowCoreThreadTimeOut(true);
//    }
//    @PostConstruct
//    public void postConstruct(){
//        threadPoolExecutor.allowCoreThreadTimeOut(true);
//    }

//    @PreDestroy
    public void preDestroy(){
        List<Runnable> unfinishedList = threadPoolExecutor.shutdownNow();
        for (Runnable unfinishedTask : unfinishedList){
            AsyncCompressThread unfinishedCompress = (AsyncCompressThread) unfinishedTask;
            log.error("压缩问题ID：" + unfinishedCompress.questionId + " 的故障日志被中断 Compress Stop-----" + new DateTime().toString("HH:mm:ss.SSS"));
        }
    }

    /**
     * 根据选择的时间段及风机（可无）查询故障详情及定位
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> questionReasonQuery(Map params) {
        //设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> questionReasonList = sqlite3Template.selectList("FaultDealSQL.qryQuestionReason", params);
        // 每条记录添加行号
        appendRowNo(params, questionReasonList);
        return questionReasonList;
    }

    /**
     * 统计所选时间段及风机（可无）的故障已解决数
     * @param params
     * @return
     */
    public HashMap<String, Object> questionSolutedCount(Map params) {
        HashMap<String, Object> questionSolutedCount = sqlite3Template.selectOne("FaultDealSQL.cntQuestionSoluted", params);
        return questionSolutedCount;
    }

    /**
     * 查询问题详细描述
     * @param questionId
     * @return
     */
    public HashMap<String, Object> questionDetailQuery(Long questionId) {
        HashMap<String, Object> questionDetail = sqlite3Template.selectOne("FaultDealSQL.qryQuestionDetail", questionId);
        return questionDetail;
    }

    /**
     * 查询当前问题的解决方案
     * @param solutionId
     * @return
     */
    public HashMap<String, Object> questionSolutionQuery(Long solutionId) {
        HashMap<String, Object> questionSolution = sqlite3Template.selectOne("FaultDealSQL.qryQuestionSolution", solutionId);
        return questionSolution;
    }

    /**
     * 查询所有的故障描述
     * @return
     */
    public List<HashMap<String, Object>> faultCodeQuery() {
        List<HashMap<String, Object>> faultCodeList = sqlite3Template.selectList("FaultDealSQL.qryFaultCode");
        return faultCodeList;
    }

    /**
     * 根据故障描述和问题类型查询相关解决方案
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> questionExSolutionQuery(Map params) {
        //设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> questionExSolutionList = sqlite3Template.selectList("FaultDealSQL.qryQuestionExSolution", params);
        // 每条记录添加行号
        appendRowNo(params, questionExSolutionList);
        return questionExSolutionList;
    }

    /**
     * 问题闭环处理
     * @param params
     */
    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void questionSolutionSubmit(Map params) {
        // 先判断solution_id是否为空，不为空表示选择已有解决方案，为空表示新增解决方案
        int flagInsUpd;
        if(StringUtils.isEmpty(params.get("solution_id"))){
            flagInsUpd = sqlite3Template.insert("FaultDealSQL.insQuestionSolution", params);
            if (flagInsUpd > 0)
                flagInsUpd = sqlite3Template.update("FaultDealSQL.updSolutionHitAdd", params);
        }else{
            flagInsUpd = sqlite3Template.update("FaultDealSQL.updSolutionHitAdd", params);
        }

        if (flagInsUpd > 0){
            flagInsUpd = sqlite3Template.update("FaultDealSQL.updQuestionInfo", params);
            if (flagInsUpd > 0)
                return;
        }
        throw new ReportException(CLOSEDLOOPHANDLE_FAILURE);
    }

    /**
     * 问题闭环清空，将已解决的问题改成未解决
     * @param questionId
     */
    public void questionUnsolute(Long questionId) {
        int flagInsUpd = sqlite3Template.update("FaultDealSQL.updQuestionUnsolved", questionId);
        if (flagInsUpd > 0)
            return;
        throw new ReportException(CLOSEDLOOPUNHANDLE_FAILURE);
    }

    /**
     * 整理出需要打包压缩的所有文件全路径名并生成压缩包文件名
     * @param questionId
     * @param includeFiles
     * @return
     */
    public String questionLogDownload(Long questionId, HashSet<File> includeFiles) throws ParseException {
        HashMap<String, Object> logInfo = sqlite3Template.selectOne("FaultDealSQL.qryQuestionLog", questionId);
        geneIncludeFiles(logInfo, includeFiles);
        return geneCompressFileName(logInfo, questionId);
    }

    /**
     * 创建故障日志压缩任务
     * @param questionId
     * @return
     */
    public String questionLogCompress(Long questionId) throws ParseException {
        if (gzContext.contains(questionId))
            throw new NoNeedLogException(COMPRESS_WAITING);
        HashMap<String, Object> logInfo = sqlite3Template.selectOne("FaultDealSQL.qryQuestionLog", questionId);
        String fileName = geneCompressFileName(logInfo, questionId);
        String gzDir = tmpDir + File.separator + ExportTypeEnum.GZ.getSuffix().substring(1);
        File archiveFile = new File(gzDir + File.separator + fileName + ExportTypeEnum.GZ.getSuffix());
        //需要多次判断保证多线程安全并做线程总数的控制；另外文件被删除过程中请求进来这种情况概率很小，即使发生了再次请求即可，不做额外处理
        if (archiveFile.exists() && gzContext.contains(questionId))
            throw new NoNeedLogException(COMPRESS_WAITING);
        else if (archiveFile.exists() && !gzContext.contains(questionId))
            return fileName;
        else if (gzContext.size() >= MAX_POOL_SIZE + QUEUE_SIZE)
            throw new NoNeedLogException(COMPRESS_OUTOFSIZE);
        HashSet<File> includeFiles = new HashSet<>();
        geneIncludeFiles(logInfo, includeFiles);
        if (includeFiles.size() == 0)
            throw new NoNeedLogException(COMPRESS_LOGFILE_NOTEXIST);
        //文件不存在则创建任务，这边也需要多次判断保证多线程安全
        if(!gzContext.addIfAbsent(questionId))
            throw new NoNeedLogException(COMPRESS_WAITING);
        else if (archiveFile.exists()){
            gzContext.remove(questionId);
            return fileName;
        }
        //创建异步压缩任务：如果当前任务量超过核心进程数，则文件列表传空，子线程里重新计算，以减少内存占用；
        Thread asyncCompress;
        if (gzContext.size() > CORE_POOL_SIZE)
            asyncCompress = new Thread(new AsyncCompressThread(new HashSet<File>(), questionId, fileName));
        else
            asyncCompress = new Thread(new AsyncCompressThread(includeFiles, questionId, fileName));
        threadPoolExecutor.execute(asyncCompress);
        throw new NoNeedLogException(COMPRESS_NEWMISSION);
    }

    /**
     * 生成需要压缩的日志文件集
     * @param logInfo
     * @param includeFiles
     * @throws ParseException
     */
    private void geneIncludeFiles(HashMap<String, Object> logInfo, HashSet<File> includeFiles) throws ParseException {
        String errFilePath = (String) logInfo.get("err_file_path");
        String[] filePathArr = errFilePath.split(";");
        String faultNode = (String) logInfo.get("fault_node");
        String errType = (String) logInfo.get("err_type");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startTime = format.parse((String) logInfo.get("start_time"));
        Date endTime = format.parse((String) logInfo.get("end_time"));
        for (String filePathEach : filePathArr){
            if (filePathEach.contains(faultNode.toLowerCase())){
                String deepFilePath = filePathEach + File.separator + errType;
                // log文件
                File[] logFiles = new File(deepFilePath).listFiles();
                if (logFiles != null)
                    includeFiles.addAll(Arrays.asList(logFiles));
                // pcap文件 7
                int faultStart = filePathEach.indexOf(faultNode.toLowerCase());
                deepFilePath = filePathEach.substring(0, faultStart + faultNode.length() + 1)
                        + "pcap" + File.separator + new SimpleDateFormat("yyyy-MM-dd").format(startTime);
                File[] pcapFiles = new File(deepFilePath).listFiles();
                if (pcapFiles != null){
                    String pcapFileName;
                    int preStart;
                    int end;
                    String dateTime;
                    Date fileNameDate;
                    for (File eachFile : pcapFiles){
                        pcapFileName = eachFile.getName();
                        preStart = pcapFileName.indexOf("-");
                        end = pcapFileName.indexOf(".");
                        if (preStart < 0 || end < 0)
                            throw new ReportException(PCAP_FILENAME_NOTMATCH);
                        dateTime = pcapFileName.substring(preStart + 1, end);
                        SimpleDateFormat dateFormatCheck = new SimpleDateFormat("yyyy_MM_dd_HH_mm");
                        dateFormatCheck.setLenient(false);
                        try {
                            fileNameDate = dateFormatCheck.parse(dateTime);
                        } catch (ParseException e) {
                            throw new ReportException(PCAP_FILENAME_NOTMATCH);
                        }
                        if (fileNameDate.before(startTime) || fileNameDate.after(endTime))
                            continue;
                        includeFiles.add(eachFile);
                    }
                }
            }
        }
    }

    /**
     * 根据错误记录信息生成压缩包文件名
     * @param logInfo
     * @param questionId
     * @return
     */
    private String geneCompressFileName(HashMap<String, Object> logInfo, Long questionId) {
        String errFilePath = (String) logInfo.get("err_file_path");
        String[] filePathArr = errFilePath.split(";");
        String faultNode = (String) logInfo.get("fault_node");
        for (String filePathEach : filePathArr) {
            if (filePathEach.contains(faultNode.toLowerCase())) {
                // 取第一个符合条件的全路径生成压缩包文件名，正常情况也只有一个
                int materialStart = filePathEach.indexOf("material");
                int filenameEnd = filePathEach.indexOf("-00---");
                if (materialStart < 0 || filenameEnd < 0)
                    throw new ReportException(ERRFILEPATH_NOTMATCH);
                return "" + questionId + "_" + filePathEach.substring(materialStart + "material".length() + 1, filenameEnd).replace("/", "_");
            }
        }
        return null;
    }

    /**
     * 创建新的解决方案
     * @param params
     */
    public void questionSolutionCreate(Map params) {
        int flagInsUpd = sqlite3Template.insert("FaultDealSQL.insQuestionSolution", params);
        if (flagInsUpd > 0)
            return;
        throw new ReportException(CREATE_SOLUTION_FAILURE);
    }

    //异步离线压缩内部类
    @AllArgsConstructor
    private class AsyncCompressThread implements Runnable{

        HashSet<File> includeFiles;
        Long questionId;
        String fileName;

        @Override
        public void run() {
            //修改线程池及线程的名称--测试时可以使用，生产不建议用，影响性能
//            Thread.currentThread().setName("pool-compress-questionId-" + questionId);
            try {
                log.info("开始压缩问题ID：" + questionId + " 的故障日志 Compress Start-----" + new DateTime().toString("HH:mm:ss.SSS"));
                if(includeFiles.size() == 0){
                    HashMap<String, Object> logInfo = sqlite3Template.selectOne("FaultDealSQL.qryQuestionLog", questionId);
                    geneIncludeFiles(logInfo, includeFiles);
                }
                GZExportBean gzBean = new GZExportBean(fileName, includeFiles, tmpDir + File.separator + ExportTypeEnum.GZ.getSuffix().substring(1));
                FileIEUtil fileIEUtil = new FileIEUtil(gzBean, null);
                fileIEUtil.exportFile();
                log.info("结束压缩问题ID：" + questionId + " 的故障日志 Compress End-----" + new DateTime().toString("HH:mm:ss.SSS"));
            } catch (Exception e) {
                log.error("压缩问题ID：" + questionId + " 的故障日志时出现错误 Compress Error：", e);
            }
            gzContext.remove(questionId);
        }
    }
}
