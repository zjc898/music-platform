package com.music.platform.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FileVO {

    private String url;

    private String name;

    private long size;

    private String contentType;
}
