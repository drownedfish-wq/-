package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Music;
import com.cxx.mapper.MusicMapper;
import com.cxx.service.MusicService;
import org.springframework.stereotype.Service;

/**
 * &#064;Title:  MusicServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/5/7 14:10
 * &#064;description:
 */
@Service
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {
}
