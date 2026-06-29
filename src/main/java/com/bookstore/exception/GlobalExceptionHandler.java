package com.bookstore.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Kích thước upload vượt quá giới hạn cấu hình!");
        
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/admin/products");
    }
    
    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException() {
        return "error/500";
    }
}
