package com.mishka.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler
{
    /**
     * Метод обработки ошибок, связанных с валидацией переданных аргументов
     * @param ex объект исключения
     * @param request объект http-запроса
     * @return объект ModelAndView, представляющий шаблон "error"
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleIllegalArgument (IllegalArgumentException ex, HttpServletRequest request)
    {
        return createErrorPage(ex.getMessage(), HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Метод обработки ошибок, связанных с преобразованием параметров http-запроса
     * @param ex объект исключения
     * @param request объект http-запроса
     * @return объект ModelAndView, представляющий шаблон "error"
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request)
    {
        return createErrorPage("Переданы данные неверного формата!", HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Метод создания html-страницы "error"
     * @param message описание ошибки
     * @param status код ошибки
     * @param request объект запроса
     * @return объект ModelAndView, представляющий шаблон "error"
     */
    private ModelAndView createErrorPage(String message, HttpStatus status, HttpServletRequest request)
    {
        ModelAndView modelAndView = new ModelAndView("error");

        modelAndView.addObject("errorMessage", message);
        modelAndView.addObject("statusCode", status.value());
        modelAndView.addObject("requestURI", request.getRequestURI());

        modelAndView.setStatus(status);
        return modelAndView;
    }

}
