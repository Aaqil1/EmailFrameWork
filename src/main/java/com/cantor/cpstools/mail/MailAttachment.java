package com.cantor.cpstools.mail;

import org.springframework.core.io.InputStreamSource;

import lombok.Builder;
import lombok.Getter;

@Builder
public class MailAttachment {
    @Getter	String filename;
    @Getter InputStreamSource inputStreamSource;
}