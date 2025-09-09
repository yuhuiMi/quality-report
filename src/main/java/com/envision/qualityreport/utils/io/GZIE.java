package com.envision.qualityreport.utils.io;

import com.envision.qualityreport.entity.GZExportBean;
import com.envision.qualityreport.enums.ExportTypeEnum;
import com.envision.qualityreport.service.FaultDealService;
import lombok.AllArgsConstructor;
import lombok.Cleanup;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;
import org.apache.commons.compress.utils.IOUtils;

import java.io.*;

import static com.envision.qualityreport.enums.ConstantInterface.CPU_LOGIC_CORES;
import static com.envision.qualityreport.enums.ConstantInterface.CPU_OVERTIME_MILLIS;


/**
 * GZIE
 *
 * @author yangkang
 * @date 2019/10/16
 */
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class GZIE implements FileIE {
    private GZExportBean gzExportBean;

    @Override
    public void exportFile(OutputStream out) throws IOException {
    }

    @Override
    public void exportFile() throws IOException {
        long startMillis = System.currentTimeMillis();
        boolean tooLong = false;
        int activeCount;
        int multiNum = 1;
        @Cleanup FileOutputStream fos = new FileOutputStream(new File(gzExportBean.getTargetDir() + File.separator + gzExportBean.getFileNameKey() + ExportTypeEnum.GZ.getSuffix()));
        @Cleanup BufferedOutputStream bos = new BufferedOutputStream(fos);
        @Cleanup GzipCompressorOutputStream gos = new GzipCompressorOutputStream(bos);
        @Cleanup TarArchiveOutputStream tos = new TarArchiveOutputStream(gos);
        for (File eachFile : gzExportBean.getIncludeFiles()){
            long eachStartMillis = System.currentTimeMillis();
            @Cleanup FileInputStream fis = new FileInputStream(eachFile);
            @Cleanup BufferedInputStream bis = new BufferedInputStream(fis);
            ArchiveEntry entry = tos.createArchiveEntry(eachFile, gzExportBean.getFileNameKey() + File.separator + eachFile.getName());
            tos.putArchiveEntry(entry);
            IOUtils.copy(bis, tos);
            tos.closeArchiveEntry();
            long eachEndMillis = System.currentTimeMillis();
            //超时压缩任务占CPU之和控制在50%左右
            if (tooLong || eachStartMillis - startMillis > CPU_OVERTIME_MILLIS){
                if (!tooLong){
                    tooLong = true;
                    activeCount = FaultDealService.threadPoolExecutor.getActiveCount();
                    // 服务器一般是双核，采用第二个公式更方便准确；考虑到如果是双核以上，增加大于0的判断；
//                    multiNum = 2 * (int) Math.ceil((double) activeCount / (double) CPU_LOGIC_CORES) - 1;
                    multiNum = 2 * activeCount / CPU_LOGIC_CORES - 1;
                    multiNum = multiNum > 0 ? multiNum : 1;
                }
                try {
                    Thread.sleep((eachEndMillis - eachStartMillis) * multiNum);
                } catch (InterruptedException e) {
                    log.error("压缩日志CPU控制被打断 CPU Control Was Interrupted!", e);
                }
            }
        }
    }

    @Override
    public Object importFile(InputStream in, String encoding) {
        return null;
    }
}
