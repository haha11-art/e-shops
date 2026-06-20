package com.ecommerce.common;

import lombok.Data;

/**
 * 统一响应结果封装
 * 包含状态码、消息、数据、分页信息
 */
@Data
public class Result<T> {
    /** 状态码：200-成功，400-参数错误，401-未登录，403-无权限，404-不存在，500-服务器错误 */
    private int code;
    /** 提示消息 */
    private String message;
    /** 响应数据 */
    private T data;
    /** 分页信息 */
    private PageInfo page;

    private Result() {}

    /**
     * 分页信息内部类
     */
    @Data
    public static class PageInfo {
        private int currentPage;    // 当前页码
        private int pageSize;       // 每页大小
        private long totalElements; // 总记录数
        private int totalPages;     // 总页数

        public PageInfo(int currentPage, int pageSize, long totalElements, int totalPages) {
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
        }
    }

    // ==================== 成功响应 ====================

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 带分页信息的成功响应
     */
    public static <T> Result<T> success(T data, int currentPage, int pageSize, long totalElements, int totalPages) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        result.setPage(new PageInfo(currentPage, pageSize, totalElements, totalPages));
        return result;
    }

    // ==================== 失败响应 ====================

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(int code, String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
}
