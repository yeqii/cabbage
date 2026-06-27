package com.cabbage.dal.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.sql.Types;
import java.util.Collections;

/**
 * MyBatis-Plus 代码生成器
 *
 * 使用方式：直接运行此 main 方法
 * 生成内容包括：Entity、Mapper、Mapper XML、Service、ServiceImpl、Controller
 * 输出到对应模块的目录下，生成后可直接复制使用
 */
public class CodeGenerator {

    // 数据库连接配置
    private static final String DB_URL = "jdbc:mysql://localhost:3306/cabbage?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "123456";

    // 项目根目录（根据实际情况修改）
    private static final String PROJECT_PATH = "/Users/yeqi/Documents/__aispace/cabbage";

    // 要生成的表名（多个表用逗号分隔）
    private static final String[] TABLE_NAMES = {"department"};

    public static void main(String[] args) {
        FastAutoGenerator.create(DB_URL, DB_USERNAME, DB_PASSWORD)
                // ==================== 全局配置 ====================
                .globalConfig(builder -> builder
                        .author("cabbage")                          // 作者
                        .outputDir(PROJECT_PATH + "/generated")      // 输出到 generated 目录，方便预览后手动拷贝
                        .enableSwagger()                             // 开启 Swagger 注解
                        .disableOpenDir()                            // 不自动打开输出目录
                )
                // ==================== 数据源配置 ====================
                .dataSourceConfig(builder -> builder
                        .typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
                            int typeCode = metaInfo.getJdbcType().TYPE_CODE;
                            // TINYINT → Integer
                            if (typeCode == Types.TINYINT) {
                                return DbColumnType.INTEGER;
                            }
                            // SMALLINT → Integer
                            if (typeCode == Types.SMALLINT) {
                                return DbColumnType.INTEGER;
                            }
                            return typeRegistry.getColumnType(metaInfo);
                        })
                )
                // ==================== 包配置 ====================
                .packageConfig(builder -> builder
                        .parent("com.cabbage")                                    // 父包名
                        .moduleName("")                                           // 不生成模块子包
                        .entity("dal.entity")                                     // Entity 包名
                        .mapper("dal.mapper")                                     // Mapper 包名
                        .service("service")                                       // Service 包名
                        .serviceImpl("service.impl")                              // ServiceImpl 包名
                        .controller("controller")                                 // Controller 包名
                        .xml("dal.mapper.xml")                                    // Mapper XML 路径
                        .pathInfo(Collections.singletonMap(
                                OutputFile.xml,
                                PROJECT_PATH + "/generated/mapper-xml"            // XML 单独输出目录
                        ))
                )

                // ==================== 策略配置 ====================
                .strategyConfig(builder -> builder
                        .addInclude(TABLE_NAMES)                                  // 要生成的表
                        // Entity 策略
                        .entityBuilder()
                            .enableLombok()                                       // 使用 Lombok
                            .enableTableFieldAnnotation()                         // 字段上加 @TableField 注解
                            .idType(com.baomidou.mybatisplus.annotation.IdType.AUTO) // 主键自增
                            .versionColumnName("version")                         // 乐观锁字段（如果有的话）
                            .logicDeleteColumnName("deleted")                     // 逻辑删除字段
                            .build()
                        // Mapper 策略
                        .mapperBuilder()
                            .enableMapperAnnotation()                             // Mapper 加 @Mapper 注解
                            .enableBaseResultMap()                                // 生成 BaseResultMap
                            .enableBaseColumnList()                               // 生成 Base_Column_List
                            .build()
                        // Service 策略
                        .serviceBuilder()
                            .formatServiceFileName("%sService")                   // Service 接口命名
                            .formatServiceImplFileName("%sServiceImpl")           // ServiceImpl 命名
                            .build()
                        // Controller 策略
                        .controllerBuilder()
                            .enableRestStyle()                                    // @RestController
                            .enableHyphenStyle()                                  // URL 用连字符风格
                            .build()
                )
                // ==================== 模板引擎 ====================
                .templateEngine(new VelocityTemplateEngine())
                // ==================== 执行 ====================
                .execute();

        System.out.println("========== 代码生成完成 ==========");
        System.out.println("输出目录: " + PROJECT_PATH + "/generated");
        System.out.println("请将生成的文件拷贝到对应模块的 src/main/java 目录下：");
        System.out.println("  Entity     → cabbage-dal");
        System.out.println("  Mapper     → cabbage-dal");
        System.out.println("  XML        → cabbage-dal/src/main/resources/mapper");
        System.out.println("  Service    → cabbage-service");
        System.out.println("  Controller → cabbage-start");
    }
}
