package com.envision.qualityreport.utils.io;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * FileIE
 *
 * @author yangkang
 * @date 2019/7/25
 */
public interface FileIE {
    void exportFile(OutputStream out) throws IOException;
    void exportFile() throws IOException;
    Object importFile(InputStream in, String encoding);
}
