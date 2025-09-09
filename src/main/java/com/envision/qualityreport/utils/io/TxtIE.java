package com.envision.qualityreport.utils.io;

import com.envision.qualityreport.entity.TxtExportBean;
import lombok.AllArgsConstructor;
import lombok.Cleanup;
import lombok.NoArgsConstructor;

import java.io.*;

/**
 * TxtIE
 *
 * @author yangkang
 * @date 2019/9/16
 */
@AllArgsConstructor
@NoArgsConstructor
public class TxtIE implements FileIE {
    private TxtExportBean txtExportBean;

    /**
     * 直接将 fileExportBean 里的文本输出到流
     * @param out
     */
    @Override
    public void exportFile(OutputStream out) throws IOException {
        @Cleanup OutputStreamWriter osw = new OutputStreamWriter(out);
        @Cleanup BufferedWriter bw = new BufferedWriter(osw);
        bw.write(txtExportBean.getTxt());
        bw.flush();
    }

    @Override
    public void exportFile() {
    }

    @Override
    public Object importFile(InputStream in, String encoding) {
        return null;
    }
}
