package com.envision.qualityreport.utils.io;

import com.envision.qualityreport.entity.SevenZExportBean;
import com.envision.qualityreport.enums.ExportTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Cleanup;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.sevenz.SevenZOutputFile;
import org.apache.commons.compress.utils.SeekableInMemoryByteChannel;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static com.envision.qualityreport.enums.ConstantInterface.SIZE_8KB;

/**
 * SevenZIE
 *
 * @author yangkang
 * @date 2019/9/30
 */
@AllArgsConstructor
@NoArgsConstructor
public class SevenZIE implements FileIE {
    private SevenZExportBean sevenZExportBean;
    
    /**
     * 实时生成压缩包下载，只适合小日志文件；
     * 如果故障日志文件很大，建议异步离线生成，后续再直接下载
     * @param out
     * @throws IOException
     */
    @Override
    public void exportFile(OutputStream out) throws IOException {
        @Cleanup BufferedOutputStream bos = new BufferedOutputStream(out);
        @Cleanup SeekableInMemoryByteChannel memoryByteChannel = new SeekableInMemoryByteChannel();
        SevenZOutputFile zOutputFile = new SevenZOutputFile(memoryByteChannel);
        SevenZArchiveEntry entry;
        HashSet<File> includeFiles = sevenZExportBean.getIncludeFiles();
        for (File eachFile : includeFiles){
            @Cleanup FileInputStream fis = new FileInputStream(eachFile);
            @Cleanup BufferedInputStream bis = new BufferedInputStream(fis);
            entry = zOutputFile.createArchiveEntry(eachFile, sevenZExportBean.getFileNameKey() + File.separator + eachFile.getName());
            zOutputFile.putArchiveEntry(entry);
            int len = -1;
            byte[] bytesIn = new byte[SIZE_8KB];
            while ((len = bis.read(bytesIn)) != -1){
                zOutputFile.write(bytesIn, 0, len);
            }
            zOutputFile.closeArchiveEntry();
        }
        zOutputFile.close();    //特殊：必须在使用SeekableInMemoryByteChannel字节数组之前手动关闭
        bos.write(memoryByteChannel.array());
        bos.flush();
    }

    @Override
    public void exportFile() throws IOException {
        //7z压缩率高，但是耗时严重
        @Cleanup SevenZOutputFile zOutputFile = new SevenZOutputFile(new File(sevenZExportBean.getTargetDir() + File.separator + sevenZExportBean.getFileNameKey() + ExportTypeEnum.SEVENZ.getSuffix()));
        for (File eachFile : sevenZExportBean.getIncludeFiles()){
            @Cleanup FileInputStream fis = new FileInputStream(eachFile);
            @Cleanup BufferedInputStream bis = new BufferedInputStream(fis);
            SevenZArchiveEntry entry = zOutputFile.createArchiveEntry(eachFile, sevenZExportBean.getFileNameKey() + File.separator + eachFile.getName());
            zOutputFile.putArchiveEntry(entry);
            int len = -1;
            byte[] bytesIn = new byte[SIZE_8KB];
            while ((len = bis.read(bytesIn)) != -1){
                zOutputFile.write(bytesIn, 0, len);
            }
            zOutputFile.closeArchiveEntry();
        }
    }

    @Override
    public Object importFile(InputStream in, String encoding) {
        return null;
    }
}
