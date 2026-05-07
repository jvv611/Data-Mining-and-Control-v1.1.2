package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.CollectSourceRepository;
import com.tutorial.boot_demo.model.CollectSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectSourceService {

    @Autowired
    private CollectSourceRepository collectSourceRepository;
//    public void SaveSourceWarningNum(String source,Integer warningNum,Integer sourceType){
//        List<CollectSource> sources = collectSourceRepository.findCollectSourcesBySourceName(source);
//        if(sources != null){
//            for (CollectSource collectSource : sources)
//            {
//                warningNum = collectSource.getWarningNum() + warningNum;
//                collectSource.setWarningNum(warningNum);
//                collectSourceRepository.save(collectSource);
//            }
//        }else{
//            System.out.println("不存在该数据源");
//        }
//    }
public void SaveSourceWarningNum(String source, Integer warningNum, Integer sourceType) {
    List<CollectSource> sources = collectSourceRepository.findCollectSourcesBySourceNameAndType(source, sourceType);
    if (sources != null && !sources.isEmpty()) {
        for (CollectSource collectSource : sources) {
            collectSource.setWarningNum(collectSource.getWarningNum() + warningNum);
            collectSourceRepository.save(collectSource);
        }
    } else {
        System.out.println("不存在该数据源");
    }
}
}
