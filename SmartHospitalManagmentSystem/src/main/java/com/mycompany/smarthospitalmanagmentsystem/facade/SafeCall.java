/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.facade;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.CommonError;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;
/**
 *
 * @author youssra67
 */
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

final class SafeCall {
    private static final Logger LOG = Logger.getLogger(SafeCall.class.getName());
    private SafeCall() {}

    static <T> Result<T> run(Supplier<Result<T>> action) {
        try {
            return action.get();
        } catch (StorageException e) {
            LOG.log(Level.SEVERE, "Storage failure...try again", e);
            return Result.fail(CommonError.STORAGE_FAILURE);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Unexpected failure", e);
            return Result.fail(CommonError.UNEXPECTED);
        }
    }
}