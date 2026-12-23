package com.cxx.upload;

import com.cxx.entity.R;
import com.cxx.utils.AliOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;

@RestController
@Slf4j
public class UploadController {
    @Resource
    private AliOSSUtils aliOSSUtils;

    @PostMapping("/upload")
    public R upload(MultipartFile file) throws Exception {
        log.info("开始文件上传：文件名：{}", file.getOriginalFilename());
        String url = aliOSSUtils.upload(file);
        log.info("文件上传完成，文件访问路径为：{}", url);
        return R.success(url);
    }
}


