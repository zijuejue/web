package edu.sufe.controller; // 请根据你的包名修改

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// 转发控制器
@Controller
public class ForwardController {
    private static final Logger LOG = LoggerFactory.getLogger(ForwardController.class);
    @GetMapping(value = {"/chathome", "/", "/about", "/other-path","/navigation"}) // 添加所有你希望前端路由处理的路径
    public String forward() {
        LOG.info("FORWARD");
        return "forward:/index.html"; // 转发到 index.html
    }
}

