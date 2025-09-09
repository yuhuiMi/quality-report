package com.envision.qualityreport.utils.io;

import com.envision.qualityreport.entity.TarExportBean;
import com.envision.qualityreport.enums.ExportTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Cleanup;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.utils.IOUtils;

import java.io.*;


/**
 * TarIE
 *
 * @author yangkang
 * @date 2019/10/16
 */
@AllArgsConstructor
@NoArgsConstructor
public class TarIE implements FileIE {
    private TarExportBean tarExportBean;

    @Override
    public void exportFile(OutputStream out) throws IOException {
    }

    @Override
    public void exportFile() throws IOException {
        @Cleanup FileOutputStream fos = new FileOutputStream(new File(tarExportBean.getTargetDir() + File.separator + tarExportBean.getFileNameKey() + ExportTypeEnum.TAR.getSuffix()));
        @Cleanup BufferedOutputStream bos = new BufferedOutputStream(fos);
        @Cleanup TarArchiveOutputStream tos = new TarArchiveOutputStream(bos);
        for (File eachFile : tarExportBean.getIncludeFiles()){
            @Cleanup FileInputStream fis = new FileInputStream(eachFile);
            @Cleanup BufferedInputStream bis = new BufferedInputStream(fis);
            ArchiveEntry entry = tos.createArchiveEntry(eachFile, tarExportBean.getFileNameKey() + File.separator + eachFile.getName());
            tos.putArchiveEntry(entry);
            IOUtils.copy(bis, tos);
            tos.closeArchiveEntry();
        }
    }

    @Override
    public Object importFile(InputStream in, String encoding) {
        return null;
    }
}
