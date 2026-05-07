package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.CollectSourceRepository;
import com.tutorial.boot_demo.dao.MissionDetailRepository;
import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.dao.StatisticsInfoRepository;
import com.tutorial.boot_demo.dto.WarningCountDTO;
import com.tutorial.boot_demo.model.CollectSource;
import com.tutorial.boot_demo.model.MissionDetail;
import com.tutorial.boot_demo.model.StatisticsInfo;
import com.tutorial.boot_demo.model.Mission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class StatisticsInfoService {
    @Autowired
    private CollectSourceRepository collectSourceRepository;
    @Autowired
    private MissionRepository missionRepository;
    @Autowired
    private StatisticsInfoRepository statisticsInfoRepository;
    @Autowired
    private MissionDetailRepository missionDetailRepository;

    public List<CollectSource> getAllCollectSources() {
        return collectSourceRepository.findAll();
    }

    public List<Mission> getMissionsByAttention() {
        return missionRepository.findMissionsByIsAttentionAndIsSentTrueByDateDesc(1);
    }
    public List<Mission> getMissionsTop10() {
        return missionRepository.findAllByOrderByDateDescTop10();
    }
    public List<Mission> getMissionsAll() {

        return missionRepository.findAllByOrderByDateDesc();
    }
    public List<Mission> getMissionsNew8() {
        return missionRepository.findTop8ByOrderByDateDesc();
    }

    //查询相似度大于80的前20条数据
    public List<MissionDetail> searchTop20Detail(){

        return missionDetailRepository.findTop20ByOverallRateGreaterThanOrderByCreatedAtDesc(1,2);
    }

    public List<MissionDetail> searchTop20DetailByUserId(Integer userId){

        return missionDetailRepository.findTop20ByUserIdThanOrderByCreatedAtDesc(1,2,userId);
    }

    //查询当日统计数据
    public StatisticsInfo getStatisticsInfo(){
        LocalDate today = LocalDate.now();
        if(!statisticsInfoRepository.existsById(today)){
            InitialToday();

        }
        return statisticsInfoRepository.findStatisticsInfoByDate(today);
    }
    public List<CollectSource> getTop6CollectSourcesByWarningNum() {
        //return collectSourceRepository.findTop6ByOrderByWarningNumDesc();
        return collectSourceRepository.findTop6ByOrderByWarningNumDesc();
    }

    //更新当日统计数据
    public void updateStatisticsInfo(int missionProgressWaringNum,int collectNum){
        LocalDate today = LocalDate.now();
//        today = today.plusDays(1);

        if(!statisticsInfoRepository.existsById(today)){
            InitialToday();

        }
        StatisticsInfo statisticsInfo=statisticsInfoRepository.findStatisticsInfoByDate(today);
        statisticsInfo.setWarningNumDay(statisticsInfo.getWarningNumDay()+missionProgressWaringNum);
        statisticsInfo.setWarningNumWeek(statisticsInfo.getWarningNumWeek()+missionProgressWaringNum);
        statisticsInfo.setWarningNumMonth(statisticsInfo.getWarningNumMonth()+missionProgressWaringNum);
        statisticsInfo.setCollectNumDay(statisticsInfo.getCollectNumDay()+collectNum);
        statisticsInfo.setCollectNumWeek(statisticsInfo.getCollectNumWeek()+collectNum);
        statisticsInfo.setCollectNumMonth(statisticsInfo.getCollectNumMonth()+collectNum);
        statisticsInfoRepository.save(statisticsInfo);

    }
    public void InitialToday(){
        LocalDate today = LocalDate.now();
        // 检查数据库中是否存在今天的记录
        if (!statisticsInfoRepository.existsById(today)) {
            StatisticsInfo statisticsInfo = new StatisticsInfo();
            statisticsInfo.setDate(today);
//            statisticsInfo.setDate(today.plusDays(1));
            statisticsInfo.setCollectNumDay(0);
            statisticsInfo.setWarningNumDay(0);

            // 获取本周一的日期
            LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            // 查询本周一到今天前一天的数据累加作为今天 warningNumWeek 和 collectNumWeek 的值，如果今天为周一则将 warningNumWeek 和 collectNumWeek 设为 0
            int warningNumWeek = 0;
            int collectNumWeek = 0;
            if (today.getDayOfWeek() != DayOfWeek.MONDAY) {
                LocalDate yesterday = today.minusDays(1);
                List<StatisticsInfo> weekRecords = statisticsInfoRepository.findStatisticsInfosByDateBetween(startOfWeek, yesterday);
                warningNumWeek = weekRecords.stream().mapToInt(StatisticsInfo::getWarningNumDay).sum();
                collectNumWeek = weekRecords.stream().mapToInt(StatisticsInfo::getCollectNumDay).sum();
            }
            statisticsInfo.setWarningNumWeek(warningNumWeek);
            statisticsInfo.setCollectNumWeek(collectNumWeek);

            // 获取本月一号的日期
            LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());

            // 查询本月一号到今天前一天的数据累加作为今天 warningNumMonth 和 collectNumMonth 的值，如果今天为一号则将 warningNumMonth 和 collectNumMonth 设为 0
            int warningNumMonth = 0;
            int collectNumMonth = 0;
            if (today.getDayOfMonth() != 1) {
                LocalDate yesterday = today.minusDays(1);
//                LocalDate yesterday = today.minusDays(0);
                List<StatisticsInfo> monthRecords = statisticsInfoRepository.findStatisticsInfosByDateBetween(startOfMonth, yesterday);
                warningNumMonth = monthRecords.stream().mapToInt(StatisticsInfo::getWarningNumDay).sum();
                collectNumMonth = monthRecords.stream().mapToInt(StatisticsInfo::getCollectNumDay).sum();
            }
            statisticsInfo.setWarningNumMonth(warningNumMonth);
            statisticsInfo.setCollectNumMonth(collectNumMonth);

            // 保存今天的记录
            statisticsInfoRepository.save(statisticsInfo);
        }

    }

    //查询近七天统计信息
    public List<StatisticsInfo> getStatisticsInfoForLastSevenDays() {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minus(7, ChronoUnit.DAYS);

        return statisticsInfoRepository.findStatisticsInfosByDateBetween(sevenDaysAgo, today);
    }
    public List<WarningCountDTO> getWarningCountsForLastSevenDays() {
        LocalDate today = LocalDate.now();
        today = today.minus(95,ChronoUnit.DAYS);
        LocalDate sevenDaysAgo = today.minus(7, ChronoUnit.DAYS);

        List<StatisticsInfo> statisticsInfos = statisticsInfoRepository.findStatisticsInfosByDateBetween(sevenDaysAgo, today);

        return statisticsInfos.stream()
                .map(statisticsInfo -> new WarningCountDTO(statisticsInfo.getDate(), statisticsInfo.getWarningNumDay()))
                .collect(Collectors.toList());
    }

    // 获取系统信息
    public ResponseEntity<Map<String, Object>> getSystemInfo() {

        HashMap<String, Object> map = new HashMap<>();
        map.put("sourceTotal", collectSourceRepository.count());
        map.put("missionTotal", missionDetailRepository.count());
        map.put("warningTotal", missionDetailRepository.countMissionDetailsByIsWarning(1));
        map.put("runtimeTotal", statisticsInfoRepository.count());

        return ResponseEntity.ok(map);
    }

    // 获取当日数据统计
    public ResponseEntity<Map<String, Object>> getCurrentDayInfo() {
        HashMap<String, Object> map = new HashMap<>();
        LocalDateTime dateTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);

        List<MissionDetail> detailList = missionDetailRepository
                .findMissionDetailByDateAndIsWarning(dateTime,1);
        HashSet<String> sourceSet = new HashSet<>();
        HashSet<String> keywordSet = new HashSet<>();

        for (MissionDetail missionDetail : detailList) {
            sourceSet.add(missionDetail.getSource());
            keywordSet.add(missionDetail.getKeywords());
        }

        StringBuilder sources = new StringBuilder();
        for (String source : sourceSet) {
            sources.append(source).append(" ");
        }

        StringBuilder keywords = new StringBuilder();
        for (String keyword : keywordSet) {
            keywords.append(keyword).append(" ");
        }
        map.put("missionTotal", missionRepository.countMissionsByDate(dateTime));
        map.put("infoTotal", missionDetailRepository.countMissionDetailByDate(dateTime));
        map.put("warningTotal", detailList.size());
        map.put("sources", sources.toString());
        map.put("keywords", keywords.toString());

        return ResponseEntity.ok(map);
    }

    // 获取当前日期前一个月每天的高中低预警数量
    public ResponseEntity<ArrayList[]> getWeeksWarningNum() {
        ArrayList[] results = new ArrayList[3];
        for (int i = 0; i < 3; i++) {
            results[i] = new ArrayList<ArrayList<Object>>();
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).minusDays(13L); // 从当前日期往前推13天

        for (int i = 0; i < 14; i++) {
            LocalDateTime end = start.plusDays(1L); // 查询范围为一天
            List<MissionDetail> list = missionDetailRepository.findMissionDetailByDate(start, end);

            long high = list.stream().filter(missionDetail -> "高".equals(missionDetail.getLevel())).count();
            long mid = list.stream().filter(missionDetail -> "中".equals(missionDetail.getLevel())).count();
            long low = list.stream().filter(missionDetail -> "低".equals(missionDetail.getLevel())).count();

            LocalDateTime finalStart = start;
            results[0].add(new ArrayList<>() {{
                add(dtf.format(finalStart));
                add(high);
                add(high);
                add("高度预警");
                add("high");
            }});
            results[1].add(new ArrayList<>() {{
                add(dtf.format(finalStart));
                add(mid);
                add(mid);
                add("中度预警");
                add("mid");
            }});
            results[2].add(new ArrayList<>() {{
                add(dtf.format(finalStart));
                add(low);
                add(low);
                add("轻度预警");
                add("low");
            }});

            start = start.plusDays(1L); // 移动到下一天
        }

        return ResponseEntity.ok(results);
    }

//    public ResponseEntity<ArrayList[]> getWeeksWarningNum () {
//        ArrayList[] results = new ArrayList[3];
//        for (int i = 0; i < 3; i++) {
//            results[i] = new ArrayList<ArrayList<Object>>();
//        }
//        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
//        LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).minusDays(29L);
//
//        for (int i=0; i<14; i++) {
//            List<MissionDetail> list = missionDetailRepository.findMissionDetailByDate(start, start.plusDays(1L));
//            long high = list.stream().map(e -> e).filter(missionDetail -> "高".equals(missionDetail.getLevel())).count();
//            long mid = list.stream().map(e -> e).filter(missionDetail -> "中".equals(missionDetail.getLevel())).count();
//            long low = list.stream().map(e -> e).filter(missionDetail -> "低".equals(missionDetail.getLevel())).count();
//
//            List<Object> row = new ArrayList<>(5);
//            LocalDateTime finalStart = start;
//            results[0].add(new ArrayList<>(){{
//                add(dtf.format(finalStart));
//                add(high);
//                add(high);
//                add("高度预警");
//                add("high");
//            }});
//            results[1].add(new ArrayList<>(){{
//                add(dtf.format(finalStart));
//                add(mid);
//                add(mid);
//                add("中度预警");
//                add("mid");
//            }});
//            results[2].add(new ArrayList<>(){{
//                add(dtf.format(finalStart));
//                add(low);
//                add(low);
//                add("轻度预警");
//                add("low");
//            }});
//            start = start.plusDays(1L);
//        }
//        return ResponseEntity.ok(results);
//    }

    public ResponseEntity<List<List<Object>>> getEverydaySourcesCount(int topN) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        List<Object> topNList = missionDetailRepository.findTopNMissionDetailCountGroupBySource(topN);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<List<Object>> results = new ArrayList<>();
        List<Object> sources = new ArrayList<>();
        results.add(new ArrayList<>(){{add("total"); add("label"); add("time"); add("uuid");}});

        CountDownLatch countDownLatch = new CountDownLatch(topN);
        List<Thread> tasks = new ArrayList<>();
        for (int i = 0; i < topN; i++) {
            int finalI = i;
            tasks.add(new Thread(() -> {
//                LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).minusDays(30L);
                LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).minusDays(29L);
                Object[] row = (Object[]) topNList.get(finalI);
                String source = (String) row[0];
                String uuid = UUID.randomUUID().toString();
                synchronized (source) {
                    sources.add(uuid);
                }

                // y label x
                Long count = missionDetailRepository.countMissionDetailBySourceBeforeDate(start, source);
                for(int idx=0; idx<30; idx++) {
                    LocalDateTime endOfDay = start.plusDays(1).minusNanos(1);

                    count += missionDetailRepository.countMissionDetailsBetweenDatesBySource(
                            start,
                            endOfDay,
                            source
                    );

                    // result时间标签应是当天start的日期
                    String dayStr = dtf.format(start);

                    List<Object> result = new ArrayList<>();
                    result.add(count);
                    result.add(source);
                    result.add(dayStr);
                    result.add(uuid);

                    synchronized (results) {
                        results.add(result);
                    }

                    start = start.plusDays(1);
                }
//                for(int idx=0; idx<30; idx++) {
//                    List<Object> result = new ArrayList<>();
////                    count += missionDetailRepository.countMissionDetailsBetweenDatesBySource(start, start.plusDays(1), source);
//                    LocalDateTime endOfDay = start.plusDays(1).minusNanos(1); // 23:59:59.999999999
//                    count += missionDetailRepository.countMissionDetailsBetweenDatesBySource(
//                            start,
//                            endOfDay,
//                            source
//                    );
//                    start = start.plusDays(1);
//                    result.add(count);
//                    result.add(source);
//                    result.add(dtf.format(start));
//                    result.add(uuid);
//                    synchronized (results) {
//                        results.add(result);
//                    }
//                }

                countDownLatch.countDown();
            }));
        }

        for (Thread task : tasks) {
            task.start();
        }

        countDownLatch.await(5, TimeUnit.SECONDS);

        results.add(sources);
        return ResponseEntity.ok(results);
    }

}