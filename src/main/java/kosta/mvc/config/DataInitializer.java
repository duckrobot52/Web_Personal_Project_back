package kosta.mvc.config;

import kosta.mvc.domain.Customer;
import kosta.mvc.domain.Goods;
import kosta.mvc.repository.CustomerRepository;
import kosta.mvc.repository.GoodsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 쇼핑몰 초기 데이터. 앱이 시작될 때 없는 상품만 넣으므로 여러 번 실행해도 중복되지 않는다.
 * 끄려면 app.seed.enabled=false
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {

        private final GoodsRepository goodsRepository;
        private final CustomerRepository customerRepository;
        private final PasswordEncoder passwordEncoder;

        record Seed(String id, String name, int price, String category) {
        }

        private static final Map<String, String> DESCRIPTIONS = Map.of(
                        "디지털", "매일 쓰는 디지털 기기를 더 편하게. 간편한 연결과 안정적인 성능으로 오래 쓰기 좋습니다.",
                        "가전", "집안일 시간을 줄여 주는 생활 가전입니다. 조작이 쉽고 관리가 간편합니다.",
                        "주방", "요리가 즐거워지는 주방 필수품. 세척과 보관이 쉬운 소재로 만들었습니다.",
                        "생활", "집을 더 정돈되고 편안하게 만드는 생활용품입니다. 어느 공간에나 잘 어울립니다.",
                        "패션", "계절에 상관없이 손이 가는 기본 아이템. 편안한 착용감과 깔끔한 핏을 갖췄습니다.",
                        "뷰티", "피부 타입에 상관없이 매일 쓰기 좋은 데일리 케어 제품입니다.",
                        "식품", "믿을 수 있는 산지에서 엄선해 신선하게 보내 드립니다.",
                        "스포츠", "운동과 아웃도어를 위한 기본 장비. 가볍고 튼튼해 처음 시작하는 분께도 좋습니다.");

        private static final List<Seed> SEEDS = List.of(
                        new Seed("DG001", "무선 블루투스 이어폰 노이즈캔슬링", 89000, "디지털"),
                        new Seed("DG002", "게이밍 기계식 키보드 텐키리스", 79000, "디지털"),
                        new Seed("DG003", "무선 버티컬 마우스", 32000, "디지털"),
                        new Seed("DG004", "27인치 QHD 모니터", 289000, "디지털"),
                        new Seed("DG005", "USB-C 멀티 허브 7in1", 39000, "디지털"),
                        new Seed("DG006", "고속 충전기 65W 2포트", 29000, "디지털"),
                        new Seed("DG007", "보조배터리 20000mAh", 35000, "디지털"),
                        new Seed("DG008", "노트북 알루미늄 거치대", 27000, "디지털"),
                        new Seed("DG009", "FHD 웹캠 마이크 내장", 45000, "디지털"),
                        new Seed("DG010", "휴대용 SSD 1TB", 119000, "디지털"),
                        new Seed("DG011", "스마트워치 피트니스 밴드", 69000, "디지털"),
                        new Seed("DG012", "블루투스 스피커 방수", 59000, "디지털"),
                        new Seed("DG013", "태블릿 거치대 각도조절", 19000, "디지털"),
                        new Seed("DG014", "무선 충전 패드 15W", 22000, "디지털"),
                        new Seed("DG015", "게이밍 헤드셋 7.1채널", 65000, "디지털"),
                        new Seed("DG016", "HDMI 2.1 케이블 2m", 12900, "디지털"),
                        new Seed("DG017", "기계식 키보드 키캡 세트", 24000, "디지털"),
                        new Seed("DG018", "마우스패드 대형 900mm", 15900, "디지털"),
                        new Seed("DG019", "스마트폰 짐벌 3축", 99000, "디지털"),
                        new Seed("DG020", "전자책 리더기 6인치", 149000, "디지털"),
                        new Seed("HA001", "무선 진공 청소기", 259000, "가전"),
                        new Seed("HA002", "에어프라이어 5.5L", 89000, "가전"),
                        new Seed("HA003", "전기포트 1.7L 스테인리스", 29000, "가전"),
                        new Seed("HA004", "제습기 16L", 219000, "가전"),
                        new Seed("HA005", "공기청정기 소형", 129000, "가전"),
                        new Seed("HA006", "전기 히터 온풍기", 59000, "가전"),
                        new Seed("HA007", "가습기 초음파 4L", 45000, "가전"),
                        new Seed("HA008", "드럼 세탁기용 건조대", 39000, "가전"),
                        new Seed("HA009", "로봇 청소기 물걸레", 349000, "가전"),
                        new Seed("HA010", "미니 냉장고 46L", 189000, "가전"),
                        new Seed("HA011", "전자레인지 23L", 99000, "가전"),
                        new Seed("HA012", "커피 머신 캡슐형", 149000, "가전"),
                        new Seed("HA013", "핸디 스팀다리미", 49000, "가전"),
                        new Seed("HA014", "헤어드라이어 1600W", 39000, "가전"),
                        new Seed("HA015", "전기 그릴 불판", 69000, "가전"),
                        new Seed("HA016", "블렌더 1.5L", 55000, "가전"),
                        new Seed("HA017", "식기세척기 6인용", 399000, "가전"),
                        new Seed("HA018", "선풍기 서큘레이터", 69000, "가전"),
                        new Seed("HA019", "음식물 처리기", 299000, "가전"),
                        new Seed("HA020", "토스터 2구", 35000, "가전"),
                        new Seed("KT001", "스테인리스 냄비 3종 세트", 69000, "주방"),
                        new Seed("KT002", "논스틱 프라이팬 28cm", 32000, "주방"),
                        new Seed("KT003", "원목 도마 대형", 25000, "주방"),
                        new Seed("KT004", "주방칼 세트 5종", 49000, "주방"),
                        new Seed("KT005", "밀폐용기 유리 10종", 39000, "주방"),
                        new Seed("KT006", "실리콘 조리도구 6종", 19000, "주방"),
                        new Seed("KT007", "머그컵 2개 세트", 18000, "주방"),
                        new Seed("KT008", "드립 커피 세트", 35000, "주방"),
                        new Seed("KT009", "수저 세트 4인", 29000, "주방"),
                        new Seed("KT010", "전기 밥솥 6인용", 119000, "주방"),
                        new Seed("KT011", "에코백 장바구니", 9900, "주방"),
                        new Seed("KT012", "양념통 6종 세트", 21000, "주방"),
                        new Seed("KT013", "행주 10매", 8900, "주방"),
                        new Seed("KT014", "텀블러 500ml", 23000, "주방"),
                        new Seed("KT015", "와인잔 2개 세트", 26000, "주방"),
                        new Seed("KT016", "계량컵 스푼 세트", 12000, "주방"),
                        new Seed("KT017", "식기 건조대 2단", 34000, "주방"),
                        new Seed("KT018", "라면 냄비 양은", 11000, "주방"),
                        new Seed("KT019", "보온 도시락", 29000, "주방"),
                        new Seed("KT020", "주방 저울 디지털", 15000, "주방"),
                        new Seed("LV001", "극세사 이불 퀸", 59000, "생활"),
                        new Seed("LV002", "메모리폼 베개", 35000, "생활"),
                        new Seed("LV003", "암막 커튼 2장", 42000, "생활"),
                        new Seed("LV004", "수납 정리함 3단", 29000, "생활"),
                        new Seed("LV005", "접이식 빨래 건조대", 33000, "생활"),
                        new Seed("LV006", "욕실 발매트", 12900, "생활"),
                        new Seed("LV007", "디퓨저 200ml", 25000, "생활"),
                        new Seed("LV008", "LED 무드등", 19000, "생활"),
                        new Seed("LV009", "멀티탭 6구 개별스위치", 17900, "생활"),
                        new Seed("LV010", "옷걸이 50개 세트", 14900, "생활"),
                        new Seed("LV011", "휴지통 페달형 20L", 27000, "생활"),
                        new Seed("LV012", "수건 10장 세트", 39000, "생활"),
                        new Seed("LV013", "욕실 선반 스테인리스", 24000, "생활"),
                        new Seed("LV014", "방향제 차량용", 9900, "생활"),
                        new Seed("LV015", "전신 거울 스탠드", 49000, "생활"),
                        new Seed("LV016", "캠핑 의자 접이식", 39000, "생활"),
                        new Seed("LV017", "우산 자동 장우산", 19900, "생활"),
                        new Seed("LV018", "청소포 정전기 100매", 11900, "생활"),
                        new Seed("LV019", "압축 지퍼백 10매", 13900, "생활"),
                        new Seed("LV020", "벽시계 무소음", 22000, "생활"),
                        new Seed("FS001", "기본 라운드 티셔츠", 15900, "패션"),
                        new Seed("FS002", "오버핏 후드 집업", 49000, "패션"),
                        new Seed("FS003", "와이드 데님 팬츠", 45000, "패션"),
                        new Seed("FS004", "경량 패딩 조끼", 59000, "패션"),
                        new Seed("FS005", "울 블렌드 머플러", 29000, "패션"),
                        new Seed("FS006", "캔버스 스니커즈", 55000, "패션"),
                        new Seed("FS007", "가죽 벨트", 25000, "패션"),
                        new Seed("FS008", "면 양말 5족", 12900, "패션"),
                        new Seed("FS009", "볼캡 모자", 19900, "패션"),
                        new Seed("FS010", "크로스백 나일론", 39000, "패션"),
                        new Seed("FS011", "니트 가디건", 52000, "패션"),
                        new Seed("FS012", "트렌치 코트", 129000, "패션"),
                        new Seed("FS013", "슬리퍼 쿠션", 17900, "패션"),
                        new Seed("FS014", "백팩 노트북 수납", 59000, "패션"),
                        new Seed("FS015", "레인 부츠", 45000, "패션"),
                        new Seed("FS016", "린넨 셔츠", 39000, "패션"),
                        new Seed("FS017", "조거 팬츠", 35000, "패션"),
                        new Seed("FS018", "기모 맨투맨", 39000, "패션"),
                        new Seed("FS019", "장갑 터치스크린", 15000, "패션"),
                        new Seed("FS020", "선글라스 편광", 33000, "패션"),
                        new Seed("BT001", "수분 크림 50ml", 28000, "뷰티"),
                        new Seed("BT002", "약산성 클렌징폼", 13900, "뷰티"),
                        new Seed("BT003", "선크림 SPF50", 19800, "뷰티"),
                        new Seed("BT004", "립밤 3개 세트", 9900, "뷰티"),
                        new Seed("BT005", "비타민 세럼 30ml", 32000, "뷰티"),
                        new Seed("BT006", "시트 마스크 10매", 15000, "뷰티"),
                        new Seed("BT007", "핸드크림 3종 세트", 18000, "뷰티"),
                        new Seed("BT008", "샴푸 1000ml", 21000, "뷰티"),
                        new Seed("BT009", "바디로션 500ml", 17000, "뷰티"),
                        new Seed("BT010", "쿠션 팩트", 29000, "뷰티"),
                        new Seed("BT011", "아이 크림", 35000, "뷰티"),
                        new Seed("BT012", "헤어 에센스", 16000, "뷰티"),
                        new Seed("BT013", "토너 패드 70매", 22000, "뷰티"),
                        new Seed("BT014", "네일 케어 세트", 14000, "뷰티"),
                        new Seed("BT015", "메이크업 브러시 8종", 26000, "뷰티"),
                        new Seed("BT016", "향수 50ml", 69000, "뷰티"),
                        new Seed("BT017", "클렌징 오일", 24000, "뷰티"),
                        new Seed("BT018", "각질 제거 필링젤", 15900, "뷰티"),
                        new Seed("BT019", "데오드란트", 11000, "뷰티"),
                        new Seed("BT020", "마스카라 볼륨", 17000, "뷰티"),
                        new Seed("FD001", "무농약 쌀 10kg", 39000, "식품"),
                        new Seed("FD002", "제주 감귤 5kg", 29000, "식품"),
                        new Seed("FD003", "견과류 한줌 30봉", 32000, "식품"),
                        new Seed("FD004", "그릭 요거트 1kg", 15900, "식품"),
                        new Seed("FD005", "원두 커피 1kg", 35000, "식품"),
                        new Seed("FD006", "유기농 녹차 티백 50개", 12000, "식품"),
                        new Seed("FD007", "꿀 1kg", 29000, "식품"),
                        new Seed("FD008", "김 선물세트", 25000, "식품"),
                        new Seed("FD009", "즉석밥 24개", 27000, "식품"),
                        new Seed("FD010", "라면 멀티팩 20봉", 18900, "식품"),
                        new Seed("FD011", "생수 2L 12병", 9900, "식품"),
                        new Seed("FD012", "올리브유 1L", 21000, "식품"),
                        new Seed("FD013", "닭가슴살 30팩", 45000, "식품"),
                        new Seed("FD014", "냉동 만두 2kg", 16900, "식품"),
                        new Seed("FD015", "현미 5kg", 24000, "식품"),
                        new Seed("FD016", "다크 초콜릿 10개", 19000, "식품"),
                        new Seed("FD017", "과일 주스 24병", 28000, "식품"),
                        new Seed("FD018", "참기름 350ml", 14000, "식품"),
                        new Seed("FD019", "멸치 볶음용 500g", 17000, "식품"),
                        new Seed("FD020", "프로틴 바 12개", 22000, "식품"),
                        new Seed("SP001", "요가 매트 10mm", 25000, "스포츠"),
                        new Seed("SP002", "덤벨 5kg 2개", 39000, "스포츠"),
                        new Seed("SP003", "폼롤러", 19000, "스포츠"),
                        new Seed("SP004", "러닝화 경량", 79000, "스포츠"),
                        new Seed("SP005", "스포츠 레깅스", 29000, "스포츠"),
                        new Seed("SP006", "줄넘기 카운터", 12000, "스포츠"),
                        new Seed("SP007", "캠핑 텐트 4인용", 159000, "스포츠"),
                        new Seed("SP008", "등산 배낭 40L", 69000, "스포츠"),
                        new Seed("SP009", "자전거 헬멧", 45000, "스포츠"),
                        new Seed("SP010", "수영 고글", 15000, "스포츠"),
                        new Seed("SP011", "테니스 라켓", 89000, "스포츠"),
                        new Seed("SP012", "축구공 5호", 29000, "스포츠"),
                        new Seed("SP013", "스포츠 물병 1L", 13000, "스포츠"),
                        new Seed("SP014", "밴드 운동 5종", 17000, "스포츠"),
                        new Seed("SP015", "등산 스틱 2개", 35000, "스포츠"),
                        new Seed("SP016", "배드민턴 라켓 세트", 32000, "스포츠"),
                        new Seed("SP017", "골프 장갑", 19000, "스포츠"),
                        new Seed("SP018", "아대 손목 보호대", 11000, "스포츠"),
                        new Seed("SP019", "캠핑 랜턴 충전식", 29000, "스포츠"),
                        new Seed("SP020", "스포츠 타월 쿨링", 9900, "스포츠"));

        @Override
        @Transactional
        public void run(ApplicationArguments args) {
                Set<String> existing = goodsRepository.findAllById(SEEDS.stream().map(Seed::id).toList())
                                .stream().map(Goods::getGoodsId).collect(Collectors.toSet());

                LocalDateTime now = LocalDateTime.now();
                List<Goods> toSave = IntStream.range(0, SEEDS.size())
                                .filter(i -> !existing.contains(SEEDS.get(i).id()))
                                .mapToObj(i -> {
                                        Seed s = SEEDS.get(i);
                                        // 재고를 골고루: 일부는 품절(0), 일부는 품절 임박(1~5)
                                        int stock = (i % 17 == 0) ? 0 : (i * 37) % 120 + 1;
                                        return new Goods(s.id(), s.name(), s.price(), stock, s.category(),
                                                        DESCRIPTIONS.get(s.category()), null)
                                                        // 카테고리를 섞어서 등록일을 매긴다 (신상품 목록이 한 카테고리로 몰리지 않게)
                                                        .registeredAt(now.minusHours(
                                                                        (long) ((i % 20) * 8 + i / 20) * 7));
                                })
                                .toList();
                goodsRepository.saveAll(toSave);

                // 둘러보기용 체험 계정
                if (!customerRepository.existsById("demo")) {
                        customerRepository.save(new Customer("demo", passwordEncoder.encode("demo1234"), "체험 고객"));
                }
        }
}
