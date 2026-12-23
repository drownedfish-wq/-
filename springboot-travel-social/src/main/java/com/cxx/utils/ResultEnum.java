package com.cxx.utils;

public enum ResultEnum {
   LOGIN_ERROR(401,"请先登录！"),
   PASSWORD_ERROR(402,"密码错误！");
   private Integer code;
   private String msg;
   private ResultEnum(Integer code, String msg){
       this.code=code;
       this.msg=msg;
   }
    public Integer getCode() {
        return code;
    }
    public String getMsg() {
        return msg;
    }
}
