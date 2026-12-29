package com.jlu.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jlu.common.Result;
import com.jlu.entity.Tank;
import com.jlu.entity.TankVO;
import com.jlu.mapper.TankMapper;
import com.jlu.service.TankService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/tank")
@Tag(name = "坦克指挥中心") // ⚡ 这个注解会把 Controller 变成雷达上的一个大菜单
public class TankController {
    @Autowired
    private TankService tankService;
    @Autowired
    private TankMapper tankMapper;
    private  static final Logger log = LoggerFactory.getLogger(TankController.class);
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ObjectMapper objectMapper; // Spring Boot 自动提供的 JSON 转换工具

    @GetMapping("/testRedis")
    public Result<String> testRedis() {
        // 1. 往 Redis 内存里写数据 (Key: Value 格式)
        stringRedisTemplate.opsForValue().set("secret_code", "Operation-W5-Success");

        // 2. 立刻从 Redis 内存里把数据读出来
        String value = stringRedisTemplate.opsForValue().get("secret_code");

        return Result.success("成功连接内存数据库！读出的口令是：" + value);
    }

    @GetMapping("/fireTank")
    @Operation(summary = "查询坦克列表（带分页和内存加速）") // ⚡ 这个注解会把具体方法变成小菜单
    public Result<PageInfo<Tank>> fire(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) throws JsonProcessingException {

        // 1. 拼接一个全局唯一的 Redis Key，比如 "tank:page:1:10"
        String redisKey = "tank:page:" + pageNum + ":" + pageSize;

        // 2. 第一步：先去 Redis 内存里查
        String cachedData = stringRedisTemplate.opsForValue().get(redisKey);

        // 3. 【命中缓存】：如果查到了，直接把 JSON 字符串反序列化成对象，立刻返回！
        if (StringUtils.hasLength(cachedData)) {
            log.info("====== ⚡ 雷达直接从 Redis 内存中提取了数据！ ======");
            // 将 JSON 字符串还原成 PageInfo 对象
            PageInfo<Tank> cachedPageInfo = objectMapper.readValue(cachedData, new TypeReference<PageInfo<Tank>>() {});
            return Result.success(cachedPageInfo);
        }

        // 4. 【未命中缓存】：如果内存里没有，老老实实去查 MySQL
        log.info("====== 🐢 Redis 没找到，正在启动机械硬盘查询 MySQL... ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Tank> list = tankMapper.selectAll();
        PageInfo<Tank> pageInfo = new PageInfo<>(list);

        // 5. 查完之后，把查到的结果转成 JSON 字符串，塞进 Redis 里！
        // 极其重要：必须设置过期时间（这里设置 5 分钟），否则内存早晚被撑爆
        String jsonToCache = objectMapper.writeValueAsString(pageInfo);
        stringRedisTemplate.opsForValue().set(redisKey, jsonToCache, 5, TimeUnit.MINUTES);

        // 6. 返回给前端
        return Result.success(pageInfo);
    }
    @PostMapping("/addTank")
    public Result<String> add(@RequestBody Tank tank) {
        tankService.addTank(tank);
        return Result.success("添加成功");
    }

    @GetMapping("/getDetails")
    @Operation(summary = "查询坦克详细武备 (@Many 演示)")
    public Result<TankVO> getDetails(@RequestParam Integer id) {
        // 调用 Service 获取拼装好的全副武装版坦克
        TankVO tankVO = tankService.getTankWithWeapons(id);
        return Result.success(tankVO);
    }

}
