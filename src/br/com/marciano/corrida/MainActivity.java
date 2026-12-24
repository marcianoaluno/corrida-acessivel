package br.com.marciano.corrida;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.net.Uri;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;
import java.util.*;
public class MainActivity extends Activity implements TextToSpeech.OnInitListener{
 TextToSpeech tts;Handler h=new Handler(Looper.getMainLooper());MediaPlayer efeito;
 SoundPool pool;int passosId=0,passosStream=0,plateiaId=0,plateiaStream=0;
 boolean correndo=false,pausado=false,segurando=false,metade=false,retaFinal=false;
 double dist=0,vel=0,total=100,tempo=0,folego=100;int posAnt=0;long ultimoToque=0;double ultimoAviso=-99;
 String[] nomes={"Rafael","Lucas","Camila","Beatriz","Diego","Thiago","Larissa","Juliana","Pedro"};
 // habilidade base e estratégia: 0 explosivo (sai forte, cansa), 1 constante, 2 chegada forte (guarda pro final)
 double[] habilidade={0.97,0.93,0.90,0.86,0.82,0.78,0.74,0.69,0.62};
 int[] estrategia={2,0,1,2,0,1,2,0,1};
 double[] odist=new double[9],ovel=new double[9],otop=new double[9],oForma=new double[9],oRitmo=new double[9],oRitmoAlvo=new double[9],oProx=new double[9],oDistAnt=new double[9];
 String[] fases={"Classificatória","Oitavas de final","Quartas de final","Semifinal","Grande final"};
 int[] faseDist={100,150,200,300,400};double[] faseForca={0.96,0.99,1.02,1.05,1.08};int[] faseAvanca={5,5,4,3,1};
 int faseCorrida=-1;Random rnd=new Random();SharedPreferences prefs;
 TextView info,folegoTxt;Button botaoCorrer;PistaView pista;
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("corrida",MODE_PRIVATE);tts=new TextToSpeech(this,this);menu();}
 public void onInit(int s){if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("pt","BR"));tts.setSpeechRate(1.15f);
  falar("Bem-vindo à Corrida Acessível! Corrida a pé com 10 participantes. Tente chegar primeiro! Você está na fase "+fases[Math.min(4,faseSalva())]+" do campeonato.");}}
 int faseSalva(){return prefs.getInt("fase",0);}int trofeus(){return prefs.getInt("trofeus",0);}
 void falar(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"m");}
 void falarDepois(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_ADD,null,"m");}
 LinearLayout tela(String titulo){ScrollView sv=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(30,30,30,30);l.setBackgroundColor(Color.rgb(30,18,8));
  TextView t=new TextView(this);t.setText(titulo);t.setTextSize(32);t.setTextColor(Color.YELLOW);t.setGravity(Gravity.CENTER);t.setContentDescription(titulo);l.addView(t);
  info=new TextView(this);info.setTextSize(22);info.setTextColor(Color.WHITE);info.setGravity(Gravity.CENTER);info.setPadding(0,20,0,20);l.addView(info);
  sv.addView(l);setContentView(sv);return l;}
 Button botao(LinearLayout l,String texto,View.OnClickListener c){Button b=new Button(this);b.setText(texto);b.setTextSize(26);b.setMinHeight(140);b.setContentDescription(texto);b.setOnClickListener(c);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,12,0,12);b.setLayoutParams(p);l.addView(b);return b;}
 void menu(){pararTudo();LinearLayout l=tela("Corrida Acessível");int f=faseSalva();
  info.setText("Corrida a pé com 10 participantes. Tente chegar primeiro!"+(f>=5?" Você já foi campeão! Troféus: "+trofeus()+".":" Campeonato: você está na "+fases[f]+". Troféus: "+trofeus()+"."));
  botao(l,"Jogar campeonato",v->campeonato());
  botao(l,"Corrida livre, escolher distância",v->corridaLivre());
  botao(l,"Como jogar",v->falar("Corrida Acessível. São 10 corredores: você e 9 adversários. Na largada, o apito toca e a plateia torce. Para correr, toque rápido e repetido no botão Correr: cada toque dá um impulso nas pernas. Se preferir, segure o botão apertado que você corre num ritmo firme. Cuidado com o fôlego: correr no máximo o tempo todo cansa, e sem fôlego você perde velocidade. Solte um pouco para recuperar o fôlego e guarde força para a reta final, quando a plateia grita mais alto. Você ouve seus passos na pista: quanto mais rápido o passo, mais rápido você está. Os adversários têm velocidades e estratégias próprias: uns saem explosivos e cansam no fim, outros são constantes, e outros guardam força e vêm voando na chegada. Eles mudam de ritmo, tropeçam e passam um no outro, então a classificação muda toda hora. Eu anuncio sua posição quando ela muda. No campeonato são 5 fases: classificatória de 100 metros, oitavas de 150, quartas de 200, semifinal de 300 e grande final de 400 metros. Chegue entre os primeiros para avançar. No fim, eu falo a classificação completa, do primeiro ao décimo lugar, com aplausos da plateia se você vencer."));
  botao(l,"Sobre o criador",v->sobre());}
 void campeonato(){LinearLayout l=tela("Campeonato");int f=faseSalva();StringBuilder sb=new StringBuilder();
  for(int i=0;i<5;i++)sb.append(fases[i]).append(", ").append(faseDist[i]).append(" metros, ").append(f>i?"concluída":(f==i?"fase atual":"bloqueada"))
   .append(". Para avançar: chegar até o ").append(faseAvanca[i]).append("º lugar.\n");
  info.setText(sb.toString()+"Troféus de campeão: "+trofeus());
  falar("Campeonato. "+(f>=5?"Você já venceu a grande final! Pode jogar de novo para ganhar outro troféu.":"Sua fase atual é "+fases[f]+", corrida de "+faseDist[f]+" metros. Chegue até o "+faseAvanca[f]+"º lugar para avançar."));
  if(f<5)botao(l,"Correr a "+fases[f]+", "+faseDist[f]+" metros",v->largada(faseDist[f],f));
  else botao(l,"Jogar o campeonato de novo",v->{prefs.edit().putInt("fase",0).apply();campeonato();});
  botao(l,"Voltar ao menu",v->menu());}
 void corridaLivre(){LinearLayout l=tela("Corrida livre");info.setText("Escolha a distância. São 10 corredores em todas.");
  falar("Escolha a distância.");
  for(int d:new int[]{100,200,400,800})botao(l,"Corrida de "+d+" metros",v->largada(d,-1));
  botao(l,"Voltar ao menu",v->menu());}
 void sobre(){LinearLayout l=tela("Sobre o criador");
  info.setText("Corrida Acessível, criado por Marciano dos Santos, natural de Maceió, Alagoas. Pessoa com deficiência visual, pai de Beverly, Lucas e Eloá. Formado em Análise de Sistemas e em Serviço Social, pós-graduado em Docência da Educação e especialista em acessibilidade.");
  falar(info.getText().toString());
  botao(l,"Falar com Marciano no WhatsApp",v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/5582996550478"))));
  botao(l,"Voltar",v->menu());}
 void largada(int metros,int fase){faseCorrida=fase;total=metros;dist=0;vel=0;tempo=0;folego=100;posAnt=0;metade=false;retaFinal=false;pausado=false;segurando=false;ultimoAviso=-99;
  double forca=fase>=0?faseForca[fase]:1.0;
  for(int i=0;i<9;i++){odist[i]=0;ovel[i]=0;oDistAnt[i]=0;
   oForma[i]=Math.max(0.9,Math.min(1.1,1.0+rnd.nextGaussian()*0.04));
   otop[i]=(6.4+habilidade[i]*3.4)*forca+rnd.nextGaussian()*0.25;
   oRitmo[i]=0.95+rnd.nextDouble()*0.07;oRitmoAlvo[i]=oRitmo[i];oProx[i]=1.5+rnd.nextDouble()*3;}
  String titulo=(fase>=0?fases[fase]+" - ":"Corrida livre - ")+metros+" metros";
  LinearLayout l=tela(titulo);
  pista=new PistaView(this);pista.setContentDescription(descricaoPista());
  float dens=getResources().getDisplayMetrics().density;
  l.addView(pista,new LinearLayout.LayoutParams(-1,(int)(520*dens)));
  folegoTxt=new TextView(this);folegoTxt.setTextSize(30);folegoTxt.setTextColor(Color.YELLOW);folegoTxt.setGravity(Gravity.CENTER);atualizarFolego();l.addView(folegoTxt);
  botaoCorrer=botao(l,"Correr! Toque rápido ou segure",v->impulso());
  botaoCorrer.setMinHeight(220);botaoCorrer.setTextSize(32);
  botaoCorrer.setContentDescription("Correr. Toque rápido e repetido para dar impulso, ou segure apertado para correr num ritmo firme.");
  botaoCorrer.setOnTouchListener((v,e)->{
   if(e.getAction()==MotionEvent.ACTION_DOWN){segurando=true;impulso();}
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)segurando=false;
   return false;});
  botao(l,"Ouvir posição e fôlego",v->falar(posicaoTexto()));
  botao(l,"Pausar ou continuar",v->{pausado=!pausado;falar(pausado?"Pausado.":"Continuando!");if(pool!=null){if(pausado){if(passosStream!=0)pool.pause(passosStream);if(plateiaStream!=0)pool.pause(plateiaStream);}else if(correndo){if(passosStream!=0)pool.resume(passosStream);if(plateiaStream!=0)pool.resume(plateiaStream);}}});
  botao(l,"Sair da corrida",v->menu());
  info.setText("Prepare-se. 10 corredores na pista: você e "+String.join(", ",nomes)+".");
  falar(titulo+". Prepare-se! 10 corredores na largada! A plateia já está torcendo!");
  tocar(R.raw.plateia_festa,0.7f);
  h.postDelayed(()->falar("Nos seus lugares..."),2600);
  h.postDelayed(()->falar("Prontos..."),3800);
  h.postDelayed(()->{tocar(R.raw.apito,1f);falar("Vai! Corre!");correndo=true;iniciarSons();h.postDelayed(this::passo,100);},5000);}
 void impulso(){if(!correndo||pausado)return;long agora=System.currentTimeMillis();
  if(agora-ultimoToque<90)return;ultimoToque=agora;
  double teto=folego>15?10.6:7.2;
  vel=Math.min(teto,vel+0.55*(folego>15?1:0.45));
  folego=Math.max(0,folego-0.9);}
 int posicao(){int p=1;for(double d:odist)if(d>dist)p++;return p;}
 String posicaoTexto(){return "Você está em "+posicao()+"º lugar de 10. Faltam "+Math.max(0,(int)(total-dist))+" metros. Fôlego em "+(int)folego+" por cento.";}
 void atualizarFolego(){if(folegoTxt!=null){folegoTxt.setText("Fôlego: "+(int)folego+"%  Posição: "+posicao()+"º");
  folegoTxt.setContentDescription("Fôlego em "+(int)folego+" por cento. Você em "+posicao()+"º lugar.");}}
 void passo(){if(!correndo)return;if(!pausado){tempo+=0.1;
   if(segurando){double teto=folego>15?9.2:6.8;vel=Math.min(teto,vel+0.32);folego=Math.max(0,folego-0.55);}
   vel=Math.max(0,vel-(vel>8.5?0.34:0.20)); // atrito: sem tocar, perde velocidade
   if(vel<6.5)folego=Math.min(100,folego+1.1); // ritmo leve recupera o fôlego
   dist+=vel*0.1;
   double frac=dist/total;
   for(int i=0;i<9;i++){
    if(tempo>=oProx[i]){double r=rnd.nextDouble();
     if(r<0.22)oRitmoAlvo[i]=1.03+rnd.nextDouble()*0.06;
     else if(r<0.45)oRitmoAlvo[i]=0.84+rnd.nextDouble()*0.09;
     else oRitmoAlvo[i]=0.95+rnd.nextDouble()*0.08+(habilidade[i]-0.8)*0.05;
     oProx[i]=tempo+2+rnd.nextDouble()*3.5;}
    oRitmo[i]+=(oRitmoAlvo[i]-oRitmo[i])*0.04;
    double est=1.0;
    if(estrategia[i]==0)est=frac<0.35?1.07:(frac>0.75?0.90:0.98);       // explosivo
    else if(estrategia[i]==2)est=frac<0.55?0.94:(frac>0.8?1.10:1.0);   // chegada forte
    double alvo=otop[i]*oForma[i]*oRitmo[i]*est;
    // vácuo: colado atrás de outro corredor, ganha empurrão para ultrapassar
    for(int j=0;j<9;j++)if(j!=i){double d=odist[j]-odist[i];if(d>1&&d<6){alvo*=1.03;break;}}
    double dv=dist-odist[i];if(dv>1&&dv<6)alvo*=1.03;
    if(ovel[i]<alvo)ovel[i]=Math.min(alvo,ovel[i]+(1.6+habilidade[i]*1.6)*0.1);
    else ovel[i]=Math.max(alvo,ovel[i]-0.25);
    // tropeço raro, conforme a habilidade
    if(rnd.nextDouble()<(1.0-habilidade[i])*0.0012&&ovel[i]>5){ovel[i]*=0.55;
     if(Math.abs(odist[i]-dist)<40&&tempo-ultimoAviso>7){ultimoAviso=tempo;falarDepois(nomes[i]+" tropeçou e perdeu velocidade!");}}
    odist[i]+=ovel[i]*0.1;}
   // ultrapassagens entre adversários perto de você
   if(tempo-ultimoAviso>7){externo:for(int a=0;a<9;a++)for(int b=0;b<9;b++)
    if(a!=b&&oDistAnt[a]<=oDistAnt[b]&&odist[a]>odist[b]+0.6&&Math.abs(odist[a]-dist)<45){
     ultimoAviso=tempo;falarDepois(nomes[a]+" passou "+nomes[b]+"!");break externo;}}
   System.arraycopy(odist,0,oDistAnt,0,9);
   ajustarSons();
   int p=posicao();
   if(posAnt!=0&&p!=posAnt)falar(p<posAnt?"Você passou! Agora em "+p+"º!":"Passaram você. Agora em "+p+"º.");
   posAnt=p;
   if(!metade&&frac>=0.5){metade=true;falarDepois("Metade da corrida! Você em "+p+"º lugar. Fôlego em "+(int)folego+" por cento.");}
   if(!retaFinal&&total-dist<=Math.max(30,total*0.15)&&dist>0){retaFinal=true;tocar(R.raw.plateia_festa,0.9f);
    falarDepois("Reta final! A plateia grita! Você em "+p+"º lugar. Dá tudo que tem!");}
   if(folego<=15&&vel>7&&tempo-ultimoAviso>9){ultimoAviso=tempo;falarDepois("Seu fôlego está acabando! Alivia um pouco para recuperar!");}
   info.setText(posicaoTexto());atualizarFolego();
   if(pista!=null){pista.invalidate();pista.setContentDescription(descricaoPista());}
   if(dist>=total){chegada();return;}}
  h.postDelayed(this::passo,100);}
 Integer[] classificacao(){Integer[] idx=new Integer[10];for(int i=0;i<10;i++)idx[i]=i-1;
  Arrays.sort(idx,(a,b)->Double.compare(b<0?dist:odist[b],a<0?dist:odist[a]));return idx;}
 void chegada(){correndo=false;pararSons();int p=posicao();Integer[] ordem=classificacao();
  boolean avancou=false,campeao=false;
  if(faseCorrida>=0&&p<=faseAvanca[faseCorrida]){avancou=true;
   if(faseCorrida==4){campeao=true;prefs.edit().putInt("fase",5).putInt("trofeus",trofeus()+1).apply();}
   else if(faseSalva()<=faseCorrida)prefs.edit().putInt("fase",faseCorrida+1).apply();}
  tocar(R.raw.apito,0.9f);
  LinearLayout l=tela("Chegada!");String txt;
  if(campeao){tocar(R.raw.vitoria,1f);h.postDelayed(()->tocar(R.raw.plateia_festa,1f),1200);
   txt="CAMPEÃO! Você venceu a grande final de "+(int)total+" metros e levantou o troféu! A plateia vai à loucura!";}
  else if(p==1){tocar(R.raw.vitoria,1f);h.postDelayed(()->tocar(R.raw.plateia_festa,0.9f),1200);
   txt="Você venceu! Primeiro lugar! A plateia aplaude de pé!"+(avancou?" Você avançou para a "+fases[faseCorrida+1]+"!":"");}
  else if(avancou){tocar(R.raw.vitoria,0.85f);txt="Você chegou em "+p+"º lugar e avançou para a "+fases[faseCorrida+1]+"! A plateia aplaude!";}
  else if(p<=3){tocar(R.raw.vitoria,0.8f);txt="Você chegou em "+p+"º lugar, no pódio! A plateia aplaude!";}
  else{tocar(R.raw.derrota,1f);txt="Você chegou em "+p+"º lugar."+(faseCorrida>=0?" Não avançou dessa vez, mas pode tentar a "+fases[faseCorrida]+" de novo.":" Não foi dessa vez. Tenta de novo!");}
  StringBuilder cls=new StringBuilder("Classificação final:\n");
  for(int i=0;i<10;i++)cls.append(i+1).append("º lugar: ").append(ordem[i]<0?"Você":nomes[ordem[i]]).append("\n");
  info.setText(txt+"\n\n"+cls);
  falar(txt);falarDepois("Classificação final da corrida.");
  for(int i=0;i<10;i++)falarDepois((i+1)+"º lugar: "+(ordem[i]<0?"Você":nomes[ordem[i]])+".");
  if(avancou&&!campeao)botao(l,"Correr a próxima fase: "+fases[faseCorrida+1],v->largada(faseDist[faseCorrida+1],faseCorrida+1));
  if(faseCorrida>=0&&!avancou)botao(l,"Tentar a "+fases[faseCorrida]+" de novo",v->largada((int)total,faseCorrida));
  if(campeao)botao(l,"Ver o campeonato",v->campeonato());
  botao(l,"Correr de novo nesta distância",v->largada((int)total,faseCorrida));
  botao(l,"Voltar ao menu",v->menu());}
 void iniciarSons(){pararSons();
  pool=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
  pool.setOnLoadCompleteListener((sp,id,st)->{if(!correndo||pausado)return;
   if(id==passosId&&passosStream==0)passosStream=sp.play(passosId,0.8f,0.8f,1,-1,0.8f);
   if(id==plateiaId&&plateiaStream==0)plateiaStream=sp.play(plateiaId,0.35f,0.35f,1,-1,1.0f);});
  passosId=pool.load(this,R.raw.passos,1);
  plateiaId=pool.load(this,R.raw.plateia,1);}
 void ajustarSons(){if(pool==null)return;
  if(passosStream!=0){float taxa=0.55f+(float)(vel/10.6)*1.05f;pool.setRate(passosStream,taxa);
   float vol=vel<0.5?0f:0.85f;pool.setVolume(passosStream,vol,vol);}
  if(plateiaStream!=0){double frac=total>0?dist/total:0;
   float vol=(float)(0.30+frac*0.45+(posicao()<=3?0.12:0)); // plateia grita mais perto da chegada e se você está na frente
   pool.setVolume(plateiaStream,Math.min(0.95f,vol),Math.min(0.95f,vol));}}
 void tocar(int id,float vol){try{if(efeito!=null)efeito.release();efeito=MediaPlayer.create(this,id);if(efeito!=null){efeito.setVolume(vol,vol);efeito.start();}}catch(Exception e){}}
 void pararSons(){if(pool!=null){if(passosStream!=0)pool.stop(passosStream);if(plateiaStream!=0)pool.stop(plateiaStream);pool.release();pool=null;passosStream=0;plateiaStream=0;}}
 void pararTudo(){correndo=false;h.removeCallbacksAndMessages(null);pararSons();}
 protected void onDestroy(){pararTudo();if(tts!=null)tts.shutdown();super.onDestroy();}
 String descricaoPista(){StringBuilder sb=new StringBuilder("Pista de corrida com 10 corredores. ");
  sb.append("Você em ").append(posicao()).append("º lugar. ");
  Integer[] ordem=classificacao();sb.append("Na frente: ");
  for(int i=0;i<3;i++)sb.append(i+1).append("º ").append(ordem[i]<0?"Você":nomes[ordem[i]]).append(". ");
  sb.append("Faltam ").append(Math.max(0,(int)(total-dist))).append(" metros para a chegada. Fôlego em ").append((int)folego).append(" por cento.");
  return sb.toString();}
 class PistaView extends View{
  Paint tinta=new Paint(Paint.ANTI_ALIAS_FLAG);
  int[] cores={Color.YELLOW,Color.RED,Color.rgb(255,130,0),Color.MAGENTA,Color.rgb(0,200,120),Color.CYAN,Color.rgb(120,80,255),Color.rgb(255,80,160),Color.GREEN,Color.WHITE};
  PistaView(android.content.Context c){super(c);setFocusable(true);}
  protected void onDraw(Canvas cv){super.onDraw(cv);int w=getWidth(),ht=getHeight();if(w==0||ht==0)return;
   float dens=getResources().getDisplayMetrics().density;
   tinta.setStyle(Paint.Style.FILL);tinta.setColor(Color.rgb(160,60,35));cv.drawRect(0,0,w,ht,tinta); // pista de atletismo
   tinta.setColor(Color.DKGRAY);cv.drawRect(10*dens,8*dens,w-10*dens,26*dens,tinta);
   tinta.setColor(Color.WHITE);tinta.setTextSize(13*dens);tinta.setTextAlign(Paint.Align.RIGHT);
   cv.drawText("CHEGADA",w-12*dens,22*dens,tinta);tinta.setTextAlign(Paint.Align.LEFT);
   double[] todas=new double[10];todas[0]=dist;for(int i=0;i<9;i++)todas[i+1]=odist[i];
   String[] rotulos=new String[10];rotulos[0]="Você";for(int i=0;i<9;i++)rotulos[i+1]=nomes[i];
   for(int i=0;i<10;i++){float x=(float)(14*dens+(Math.min(todas[i],total)/total)*(w-70*dens));
    tinta.setColor(cores[i]);cv.drawCircle(x,17*dens,6*dens,tinta);}
   float topo=34*dens,faixaH=(ht-topo)/10f;
   for(int i=0;i<10;i++){float y=topo+i*faixaH;
    tinta.setColor(i%2==0?Color.rgb(175,70,42):Color.rgb(150,55,32));
    cv.drawRect(0,y,w,y+faixaH-2*dens,tinta);
    tinta.setColor(Color.WHITE);cv.drawRect(0,y+faixaH-4*dens,w,y+faixaH-2*dens,tinta);
    int p=1;for(int j=0;j<10;j++)if(todas[j]>todas[i])p++;
    tinta.setColor(cores[i]);tinta.setTextSize(15*dens);tinta.setTypeface(Typeface.DEFAULT_BOLD);
    cv.drawText(p+"º "+rotulos[i],8*dens,y+17*dens,tinta);
    float rel=(float)((todas[i]-dist)/60.0);
    float cx=w*0.42f+rel*w*0.85f;cx=Math.max(40*dens,Math.min(w-40*dens,cx));
    float cy=y+faixaH*0.68f;
    double fase=Math.sin(tempo*10+i*1.7);
    tinta.setStrokeWidth(4*dens);tinta.setStyle(Paint.Style.STROKE);tinta.setColor(cores[i]);
    cv.drawLine(cx,cy-12*dens,cx+3*dens,cy+2*dens,tinta); // tronco inclinado
    cv.drawLine(cx+3*dens,cy+2*dens,cx+(float)(12*fase)*dens,cy+15*dens,tinta); // pernas correndo
    cv.drawLine(cx+3*dens,cy+2*dens,cx-(float)(12*fase)*dens,cy+15*dens,tinta);
    cv.drawLine(cx+1*dens,cy-9*dens,cx-(float)(10*fase)*dens,cy+1*dens,tinta); // braços
    cv.drawLine(cx+1*dens,cy-9*dens,cx+(float)(10*fase)*dens,cy+1*dens,tinta);
    tinta.setStyle(Paint.Style.FILL);cv.drawCircle(cx+2*dens,cy-18*dens,6*dens,tinta); // cabeça
   }}}
}
