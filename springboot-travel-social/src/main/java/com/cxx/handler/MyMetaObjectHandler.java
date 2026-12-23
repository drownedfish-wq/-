package com.cxx.handler; 

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler; 
import org.apache.ibatis.reflection.MetaObject; 
import org.springframework.stereotype.Component; 

import java.util.Date; 

/** 
 * MyBatis-Plus 字段自动填充处理器 
 * 适配 Date 类型的时间字段 
 */ 
@Component // 必须添加@Component注解，让Spring扫描并管理这个Bean 
public class MyMetaObjectHandler implements MetaObjectHandler { 

    /** 
     * 插入操作时自动填充 
     */ 
    @Override 
    public void insertFill(MetaObject metaObject) { 
        // 为createTime字段填充当前时间（仅插入时填充） 
        // 注意：第三个参数必须和实体类字段类型一致（Date） 
        this.strictInsertFill(metaObject, "createTime", Date.class, new Date()); 
        // 为updateTime字段填充当前时间（插入时填充） 
        this.strictInsertFill(metaObject, "updateTime", Date.class, new Date()); 
        // 为password字段填充默认值（仅插入时填充）
        this.setFieldValByName("password", "123456", metaObject);
    } 

    /** 
     * 更新操作时自动填充 
     */ 
    @Override 
    public void updateFill(MetaObject metaObject) { 
        // 为updateTime字段更新为当前时间（仅更新时填充） 
        this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date()); 
    } 
}
