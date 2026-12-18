/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util;

import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;

/**
 *
 * @author youssra67
 */
public final class Result<T> {
    private final T value;
    private final ErrorCode error;

    private Result(T value, ErrorCode error) {
        this.value = value;
        this.error = error;
    }

    public static <T> Result<T> ok(T value)          { return new Result<>(value, null); }
    public static <T> Result<T> fail(ErrorCode code) { return new Result<>(null, code); }

    public boolean isOk()       { return error == null; }
    public T getValue()         { return value; }
    public ErrorCode getError() { return error; }
}
