package com.ryu.frogsfate;
import android.app.*;
import android.view.Gravity;
import android.widget.*;

/** Help text is explicitly aligned to Game, Arena and ArenaSeries rules. */
final class ModeGuide {
 static final String[] NAMES={"클래식","운명의 한 점","운명의 등장","운명의 수확","운명의 변수","운명의 추격","운명의 발자국","운명의 영역"};
 static final String[] SHORT={"최종 착지칸을 예측하는 기본 모드","같은 참가액 · 가장 가까운 사람이 승리","선택 후 출발 위치와 배율 공개","내 개구리의 동전 수집 대결","도약 중 방향 확률이 바뀌는 예측전","움직이는 목표 개구리를 추격","30초 실시간 타일 점령전","내 거점의 영역 방문 점수 대결"};
 static final String[] PLAY={"1인 / 2~4인 · 가상 칩","2~4인 · 가상 칩","1인 / 2~4인 · 가상 칩","2~4인 · 동전 점수","2~4인 · 예측 점수","2~4인 · 추격 점수","2~4인 · 연결 점수","2~4인 · 영역 점수"};
 static final String[] PREP={"칩 단위를 선택하고 원하는 타일을 터치합니다. 여러 타일에 배치할 수 있습니다. 다인전에서 이미 다른 사람이 차지한 타일은 선택할 수 없습니다.","모두 동일한 설정 참가액으로 서로 다른 타일 한 칸씩 선택합니다.","개구리 출발 위치가 보이지 않는 상태에서 참고 배율을 확인하고 칩을 배치합니다.","자신의 색상 개구리를 서로 다른 시작 타일에 배치합니다. 121칸에는 동전이 하나씩 있습니다.","공용 개구리의 최종 예상 타일을 한 칸씩 선택합니다. 총 2~3회 도약합니다.","자신의 개구리를 서로 다른 타일에 배치합니다. 중앙 목표 타일은 시작 위치로 선택할 수 없습니다.","각자 색상이 다른 개구리를 원하는 시작 타일에 배치합니다.","각자 서로 다른 거점 한 칸을 선택합니다. 각 타일은 직선거리 기준 가장 가까운 거점의 영역이며 동률은 중립입니다."};
 static final String[] FLOW={"선택을 마치면 개구리가 중앙에서 설정된 횟수만큼 도약합니다. 타일별 배율과 보유 자산·지급 제한을 확인하세요.","전원 선택을 마치면 공용 개구리가 중앙에서 도약합니다. 마지막 착지점과 각 선택 타일의 직선거리를 비교합니다.","선택을 잠근 후 무작위 출발 위치가 공개되고 배율이 다시 계산됩니다. 이후 도약을 시작합니다. 확정 배율은 최대 500배입니다.","개구리들이 동시에 무작위 인접 칸으로 도약합니다. 충돌 없는 이동으로 처음 도착한 동전 칸에서 1개를 얻습니다.","첫 도약은 균등, 이후 1~2회 도약 간격으로 상·하·좌·우 중 한 방향의 이동 가중치가 3배로 바뀝니다. 보드 밖 방향은 제외합니다.","각 개구리는 움직이는 목표에 가까운 인접 칸을 자동 선택합니다. 5회·10회 도약 후 경기 중이라면 차례대로 인접 빈칸에 재배치하거나 패스할 수 있습니다.","30초 동안 0.5초마다 모든 개구리가 무작위 인접 칸으로 동시에 도약합니다. 착지 칸은 자신의 색으로 덮어씁니다.","공용 개구리의 착지 영역 소유자가 득점합니다. 중앙에서의 실제 이동 확률을 계산하여 예상 방문 횟수가 적은 영역의 착지 점수를 높입니다."};
 static final String[] WIN={"최종 착지 타일에 놓은 칩에 확정 배율을 적용해 지급합니다. 나머지 칩은 차감됩니다. 전체 경기 순위는 최종 자산 기준입니다.","최종 착지점에 가장 가까운 플레이어가 참가액 합계를 가져갑니다. 동률이면 공동 분배하며 나머지 1C 단위는 턴 순서로 배분합니다.","최종 착지칸의 확정 배율로 지급합니다. 출발 위치 공개 후 도달 불가능으로 판정된 선택은 환급됩니다. 전체 경기 순위는 최종 자산 기준입니다.","획득한 동전 개수가 점수입니다. 가장 많이 모은 사람이 라운드 승리입니다.","최종 점수는 20 − 상하좌우 칸 거리(맨해튼 거리), 최소 0점입니다. 가장 높은 점수가 승리합니다.","충돌 없이 목표와 같은 칸에 도달하면 2점입니다. 최대 점수가 라운드 승리입니다.","상하좌우 연결 그룹마다 칸 수−1점을 합산합니다. 단독 1칸은 0점이며 경기 종료 시 최고 점수가 승리합니다.","예상 방문 횟수 대비 실제 방문 횟수 × 100점을 반올림한 최종 점수가 가장 높은 사람이 승리합니다. 중립 칸은 0점입니다."};
 static final String[] NOTE={"칩 배치는 선택 잠금 전 취소할 수 있습니다. 개구리의 지급 가능 한도 때문에 배치가 제한될 수 있습니다.","개구리와 자산을 겨루는 것이 아니라 플레이어끼리 참가액을 놓고 경쟁합니다.","등장 전 배율은 참고값입니다. 확정 배율과 같다고 가정하지 마세요.","동일 목표칸 충돌 시 원위치 복귀, 도약 기회 소진, 동전 없음. 복귀를 막는 이동도 취소되며 서로 자리 교환은 허용됩니다. 시작 위치 동전은 배치만으로 획득하지 않습니다.","최종 거리는 대각선 직선거리가 아닌 가로 거리 + 세로 거리입니다. 예: 가로 2칸, 세로 3칸이면 15점.","충돌 규칙이 적용되며 재배치 자체로는 득점하지 않습니다.","동일 타일 동시 착지는 원위치 복귀·기존 색 유지. 대각선은 연결되지 않습니다. 백그라운드에서는 일시 정지합니다.","거점 재터치 또는 선택 취소로 시작 전 변경 가능합니다. 예상 방문 횟수는 이동 경로와 보드 경계까지 반영합니다."};
 static void paragraph(LinearLayout l,String heading,String body){TextView h=RoyalUI.label(l.getContext(),heading,16);h.setTextColor(RoyalSkin.LIGHT);h.setGravity(Gravity.START);RoyalUI.add(l,h);TextView t=RoyalUI.label(l.getContext(),body,14);t.setGravity(Gravity.START);t.setTypeface(android.graphics.Typeface.DEFAULT);t.setLineSpacing(RoyalUI.dp(l.getContext(),3),1f);RoyalUI.add(l,t);}
 static void detail(Activity host,int id,Runnable back){LinearLayout l=RoyalUI.column(host);Dialog d=RoyalUI.panel(host,NAMES[id]+" · 게임 방법",l);
  paragraph(l,"참가 방식",PLAY[id]);paragraph(l,"01  경기 준비",PREP[id]);paragraph(l,"02  진행 방법",FLOW[id]);paragraph(l,"03  득점과 승리",WIN[id]);paragraph(l,"04  주의 사항",NOTE[id]);
  if(id>=3)paragraph(l,"종합 경기","라운드 우승 횟수 → 누적 점수 순으로 비교하며 둘 다 같으면 공동 순위입니다.");
  RoyalUI.add(l,RoyalUI.button(host,back==null?"닫기":"‹ 도움말 목록",RoyalUI.NEUTRAL,()->{d.dismiss();if(back!=null)back.run();}));}
 static void index(Activity host){LinearLayout l=RoyalUI.column(host);Dialog d=RoyalUI.panel(host,"게임 방법 · 8종 모드",l);
  paragraph(l,"공통 안내","11 × 11 보드에서 플레이합니다. 환경설정에서 일반 모드 도약 횟수와 경기 라운드 수를 조절할 수 있습니다(0은 무제한). 변수는 2~3회, 발자국은 30초 고정입니다. 라운드·종합 리포트에서 경기 결과와 기록을 확인할 수 있습니다. 모든 칩과 동전은 무료 가상 자원으로 현금 가치가 없습니다.");
  for(int i=0;i<NAMES.length;i++){final int k=i;RoyalUI.add(l,RoyalUI.button(host,NAMES[i]+"\n"+SHORT[i],i<3?RoyalUI.BLUE:RoyalUI.GREEN,()->{d.dismiss();detail(host,k,()->index(host));}));}
  RoyalUI.add(l,RoyalUI.button(host,"닫기",RoyalUI.NEUTRAL,d::dismiss));}
 static void select(Activity host,String title,int[] ids,java.util.function.IntConsumer start){LinearLayout l=RoyalUI.column(host);Dialog d=RoyalUI.panel(host,title,l);
  for(int i:ids){final int k=i;RoyalUI.add(l,RoyalUI.button(host,NAMES[i]+"\n"+SHORT[i]+"\n"+PLAY[i],i<3?RoyalUI.BLUE:RoyalUI.GREEN,()->{d.dismiss();start.accept(k);}));if(i<3)RoyalUI.add(l,RoyalUI.button(host,"ⓘ "+NAMES[i]+" 게임 방법",RoyalUI.NEUTRAL,()->{d.dismiss();detail(host,k,()->select(host,title,ids,start));}));}
  RoyalUI.add(l,RoyalUI.button(host,"취소",RoyalUI.NEUTRAL,d::dismiss));}
}
