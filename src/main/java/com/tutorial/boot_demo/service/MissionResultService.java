package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.MissionDetailRepository;
import com.tutorial.boot_demo.dao.MissionProgressRepository;
import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.MissionProgress;
import com.tutorial.boot_demo.model.SourceData;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONTokener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@Service
public class MissionResultService {
    private static final Logger logger = LoggerFactory.getLogger(MissionResultService.class);

    @Autowired
    private MissionProgressRepository missionProgressRepository;

    @Autowired
    private MissionDetailRepository missionDetailRepository;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private CollectSourceService collectSourceService;

    @Autowired
    private StatisticsInfoService statisticsInfoService;

    @Autowired
    private ScheduledDailyEmailService scheduledDailyEmailService;

    @Value("${upload.directory}")
    private String uploadDirectory;


    //查询任务详情相关details
    public Page<MissionDetail> searchMissionDetailByMissionId(Integer missionId, Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<MissionDetail> missionDetails = missionDetailRepository.findMissionDetailsByParams(missionId, limit, offset);
        long total = missionDetailRepository.countByParams(missionId);
        return new PageImpl<>(missionDetails, pageable, total);
    }
    public MissionDTO findMissionByMissionId(Integer missionId){
        Mission mission=missionRepository.findMissionByMissionId(missionId);
        MissionDTO missionDTO= MissionDTO.from(mission);
        return missionDTO;
    }
    public Mission searchMissionByMissionId(Integer missionId){
        return missionRepository.findMissionByMissionId(missionId);
    }

    public List<MissionProgress> searchMissionProgressByMissionId(Integer missionId){
        return missionProgressRepository.findMissionProgressesByMission_MissionId(missionId);
    }

    public List<MissionDetail> searchMissionDetailByMissionId(Integer missionId){
        return missionDetailRepository.findByIsWarningAndMissionId(1,missionId);
    }
    public List<MissionDetail> searchMissionDetailByProgressId(Integer missionSubId){
        return missionDetailRepository.findMissionDetailByMissionProgress_MissionSubId(missionSubId);
    }

    public void readAndSaveMissionData(String fileName,String noJsonFileName) {
        String filePath = uploadDirectory + '/' + fileName;

        List<MissionDetail> attentionDetails = new ArrayList<>(); // 用于收集重点任务详情

        try (BufferedReader br = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            JSONObject jsonObject = new JSONObject(new JSONTokener(br));

            // 创建并保存 MissionProgress 对象
            MissionProgress missionProgress = new MissionProgress();
            Mission mission1 = missionRepository.getMissionByMissionId(jsonObject.getInt("missionid"));
            if(mission1 == null){
                logger.error("missionId不存在");
                return;
            }
            missionProgress.setMission(mission1);
            missionProgress.setDeviceId(jsonObject.getString("deviceid"));

            //获取关键词
            String keywords = mission1.getKeywords();

            //获取userId

            Integer userId = Math.toIntExact(mission1.getUser().getUserId());
            missionProgress.setUserId(userId);

            // 获取 "missionsubid" 字段的值
            Integer missionsubid = jsonObject.getInt("missionsubid");
            missionProgress.setSubId(missionsubid);

            //获取"failure_visit"和"failure_get"的值
            Integer failure_visit = jsonObject.optInt("failure_visit", 0);
            Integer failure_get = jsonObject.optInt("failure_get", 0);
            String failure_id = jsonObject.optString("failure_id", null);
            missionProgress.setFailureId(failure_id);
            missionProgress.setFailureVisit(failure_visit);
            missionProgress.setFailureGet(failure_get);


            //获取警告阈值和划分等级
            double threshold = jsonObject.getDouble("threshold");
            double level = (100 - threshold) / 3;
            double level1 = threshold + level;
            double level2 = level1 + level;

            //获取source
            JSONObject sourceJson = jsonObject.getJSONObject("missiondetail");
            String firstSource = sourceJson.keySet().stream().findFirst().map(key -> sourceJson.getJSONObject(key).optString("source", null)).orElse(null);
//            String deviceType = sourceJson.optString("deviceType", null);

            //获取警告数量
            JSONObject alertjson = jsonObject.getJSONObject("missiondetail");
            Iterator<String> alertkeys = alertjson.keys();
            int newAlertCountw = 0;

            while (alertkeys.hasNext()) {
                String key = alertkeys.next();
                JSONObject detailJson = alertjson.getJSONObject(key);
                JSONObject entryResultJson = detailJson.getJSONObject("entey_result");
                double similarity = entryResultJson.getDouble("similarity");
                if (similarity >= threshold) {
                    newAlertCountw++; // 每次循环计数加一
                }
            }
            int newAlertCount = newAlertCountw;

            //更新采集源的警告数量
            collectSourceService.SaveSourceWarningNum(firstSource,newAlertCount,mission1.getDeviceType());

            int newAnalysisCount = jsonObject.getInt("analysiscount_cur");
            int allAnalysisCount = jsonObject.getInt("analysiscount");

            missionProgress.setWarningNum(newAlertCount);
            missionProgress.setAnalysisCount(newAnalysisCount);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            missionProgress.setTime(LocalDateTime.parse(jsonObject.getString("currenttime"), formatter));

            // 更新 Mission 警告数量及进度
            int missionId = jsonObject.getInt("missionid");
            int overFlag = jsonObject.getInt("over_flag");
            missionRepository.findById(missionId).ifPresent(mission -> {
                mission.setWarningNum(mission.getWarningNum() + newAlertCount);
                int newCollectCount = newAnalysisCount+mission.getCollectCount();
                mission.setCollectCount(newCollectCount);

                //更新各爬取源的采集数
                String siteSum = mission.getSiteSum();
                String newSiteSum = updateSiteSum(siteSum,firstSource,newAnalysisCount);
                mission.setSiteSum(newSiteSum);

                //爬取源任务未结束的任务进度更新
                if(overFlag == 0){
                    double updatedProgress = mission.getProgress() + (100 * (double) newAnalysisCount / mission.getMissionSum());
                    if(updatedProgress > 100){
                        updatedProgress = 100;
                    }
                    BigDecimal roundedProgress = BigDecimal.valueOf(updatedProgress).setScale(2, RoundingMode.HALF_UP);
                    mission.setProgress(roundedProgress.doubleValue());
                } else if (overFlag == 1) { //爬取源任务结束的任务进度更新
                    String site = mission.getSite();
                    List<SourceData> sourceDataList = parseInput(site);
                    for (SourceData data : sourceDataList) {
                        // 比较 site 和 firstSource
                        if (data.getSite().equals(firstSource)) {
                            int last = Math.abs(data.getRank() - allAnalysisCount);
                            int lastNumb = last + newAnalysisCount;
                            double updatedProgress = mission.getProgress() + (100 * (double) lastNumb / mission.getMissionSum());
                            if(updatedProgress > 100){
                                updatedProgress = 100;
                            }
                            if(updatedProgress > 95){
                                updatedProgress = 100;
                            }
                            BigDecimal roundedProgress = BigDecimal.valueOf(updatedProgress).setScale(2, RoundingMode.HALF_UP);
                            mission.setProgress(roundedProgress.doubleValue());
                        }
                    }
                }
                missionRepository.save(mission);
            });

            // 解析并保存 MissionDetail 列表
            List<MissionDetail> missionDetails = new ArrayList<>();
            JSONObject missionDetailJson = jsonObject.getJSONObject("missiondetail");
            Iterator<String> keys = missionDetailJson.keys();

            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject detailJson = missionDetailJson.getJSONObject(key);
                String itemId = key;

                // 构建文件路径
                String itemFolderPath = uploadDirectory + "/" + noJsonFileName + "/" +itemId;

                int fileMax = 6; // 定义文件路径数量的阈值，例如 10
                int fileCount = 0;  // 初始化文件计数器
                StringBuilder resultRouteBuilder = new StringBuilder();
                File itemFolder = new File(itemFolderPath);

                // 创建 MissionDetail 对象并赋值
                MissionDetail detail = new MissionDetail();
                String Link = detailJson.optString("link", null);

                detail.setLink(Link);

                //构建文件路径
                if (itemFolder.exists() && itemFolder.isDirectory()) {
                    for (File file : itemFolder.listFiles()) {
                        if (file.isFile()) {
                            String resultRoute = null;
                            // 检查是否已达到阈值
                            if (fileCount <= fileMax) {
                                resultRoute = noJsonFileName + "/"
                                        + itemId + "/" + file.getName();
                                fileCount++; // 更新计数器
                            }

                            //判断是否为安卓链接图片
                            if((file.getName()).equalsIgnoreCase("link.png")){
                                String linkPhone = noJsonFileName + "/"
                                        + itemId + "/" + "link.png";
                                detail.setLink(linkPhone);
                            }


                            if (resultRouteBuilder.length() > 0) {
                                resultRouteBuilder.append(",");
                            }
                            resultRouteBuilder.append(resultRoute);
                        }
                    }
                }

                detail.setMissionId(missionId);
                detail.setSource(detailJson.getString("source"));
                detail.setItemId(key);
                String title = detailJson.optString("title", null);

                // 检查 title 是否为 null、空字符串或 "None"，并赋予默认值
                if (title == null || title.isEmpty() || "None".equalsIgnoreCase(title)|| "null".equalsIgnoreCase(title)){
                    title = "无标题";
                }

                detail.setTitle(title);

                //                detail.setTitle(detailJson.getString("title"));
                // 提取 entey_result 中的数据并赋值
                JSONObject entryResultJson = detailJson.getJSONObject("entey_result");
                detail.setTextSimilarityRate(entryResultJson.getDouble("text"));
                // 检查是否有 "image" 字段
                if (entryResultJson.has("image") && !entryResultJson.isNull("image")) {
                    // 获取 "image" 字段的值
                    detail.setImageRate(entryResultJson.getDouble("image"));
                } else if (entryResultJson.has("picture") && !entryResultJson.isNull("picture")) {
                    // 如果没有 "image" 字段，则尝试获取 "picture" 字段的值
                    detail.setImageRate(entryResultJson.getDouble("picture"));
                } else {
                    // 如果两个字段都不存在，设置一个默认值
                    detail.setImageRate(0.0);
                }
                detail.setAudioRate(entryResultJson.getDouble("audio"));
                detail.setVideoRate(entryResultJson.getDouble("video"));
                double similarity = entryResultJson.getDouble("similarity");
                detail.setOverallRate(similarity);
                //判断是否为告警
                if(similarity >= threshold)
                {
                    detail.setIsWarning(1);

                    //计算告警等级
                    if(similarity < level1){
                        detail.setLevel("低");
                    }else if(similarity < level2) {
                        detail.setLevel("中");
                    }else{
                        detail.setLevel("高");
                    }
                }else{
                    detail.setIsWarning(0);
                    detail.setLevel("非警告");
                }

                // 判断重点任务告警，收集到列表，而不是立即发送邮件
                if (mission1.getIsAttention() == 1 && similarity >= threshold) {
                    detail.setIsAttention(1);
                    detail.setLevel("重");
                    attentionDetails.add(detail);
                }

                detail.setDate(LocalDateTime.parse(jsonObject.getString("currenttime"), formatter));
                detail.setResultRoute(resultRouteBuilder.toString()); // 设置 result_route
                detail.setMissionProgress(missionProgress); // 确保引用的是已保存的 MissionProgress
                detail.setKeywords(keywords);
                detail.setUserId(userId);
                detail.setIsMark(2);
                detail.setMissionType(mission1.getDeviceType());

                missionDetails.add(detail);
            }

            missionDetailRepository.saveAll(missionDetails); // 保存 MissionDetail 列表
            statisticsInfoService.updateStatisticsInfo(newAlertCount,newAnalysisCount);

            // 解析完毕后，批量发送重点任务告警邮件
            if (!attentionDetails.isEmpty()) {
                scheduledDailyEmailService.sendMissionDetailsBatchToAllScheduledEmails(attentionDetails);
            }


        } catch (IOException e) {
            logger.error("Error reading file", e);
        } catch (JSONException e) {
            logger.error("Error parsing JSON", e);
        } catch (Exception e) {
            logger.error("Unexpected error", e);
        }
    }

    public static List<SourceData> parseInput(String input) {
        List<SourceData> sourceDataList = new ArrayList<>();
        String[] items = input.split(",");

        for (String item : items) {
            String[] parts = item.split("\\*");  // 修改这里
            if (parts.length == 2) {
                String site = parts[0].trim();
                int rank = Integer.parseInt(parts[1].trim());
                sourceDataList.add(new SourceData(site, rank));
            }
        }

        return sourceDataList;
    }

    public String updateSiteSum(String siteSum, String firstSource, int newAnalysisCount) {
        // 将siteSum字符串拆分为单个站点*数字的字符串数组
        String[] siteArray = siteSum.split(",");

        // 用来存储更新后的站点信息
        List<String> updatedSiteList = new ArrayList<>();

        for (String site : siteArray) {
            // 通过 * 分割站点和数字
            String[] parts = site.split("\\*");
            String siteName = parts[0];
            int siteCount = Integer.parseInt(parts[1]);

            // 如果当前站点名称等于firstSource，更新数字
            if (siteName.equals(firstSource)) {
                siteCount += newAnalysisCount;
            }

            // 将更新后的站点信息重新组合为“站点名*数字”并加入到列表
            updatedSiteList.add(siteName + "*" + siteCount);
        }

        // 将更新后的站点信息用英文逗号连接起来并返回
        return String.join(",", updatedSiteList);
    }

}
