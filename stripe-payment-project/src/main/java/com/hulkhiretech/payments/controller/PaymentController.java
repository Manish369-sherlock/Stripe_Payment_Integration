package com.hulkhiretech.payments.controller;

import org.springframework.web.bind.annotation.*;
import com.hulkhiretech.payments.dto.CreatePaymentDTO;
import com.hulkhiretech.payments.dto.PaymentDTO;
import com.hulkhiretech.payments.pojo.CreatePaymentReq;
import com.hulkhiretech.payments.pojo.PaymentRes;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/v1/payments")
@Slf4j
public class PaymentController {

    private ModelMapper modelMapper;
    private PaymentService paymentService;

    public PaymentController(PaymentService paymentService, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentRes> createPayment(@RequestBody CreatePaymentReq createPaymentReq) {
        log.info("Invoked createPayment || createPaymentreq:" + createPaymentReq);
        CreatePaymentDTO paymentDTO = modelMapper.map(createPaymentReq, CreatePaymentDTO.class);

        PaymentDTO response = paymentService.createPayment(paymentDTO);
        PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);

        log.info("Returning paymentRes: " + paymentRes);
        return new ResponseEntity<>(paymentRes, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentRes> getPayment(@PathVariable String id) {
        log.info("Invoked getPayment || id:" + id);
        
        PaymentDTO response = paymentService.getPayment(id);
        PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);

        log.info("Returning paymentRes: " + paymentRes);
        return new ResponseEntity<>(paymentRes, HttpStatus.OK);
    }

    @PostMapping("/{id}/expire")
    public ResponseEntity<PaymentRes> expirePayment(@PathVariable String id) {
        log.info("Invoked expirePayment || id:" + id);
        
        PaymentDTO response = paymentService.expirePayment(id);
        PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);
        
        log.info("Returning paymentRes: " + paymentRes);
        return new ResponseEntity<>(paymentRes, HttpStatus.OK);
    }
}
