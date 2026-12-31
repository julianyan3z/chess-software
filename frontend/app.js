import { ChessService } from './application/chess-service.js';
import { PlayerSession } from './application/player-session.js';
import { BrowserSessionTokenStorage } from './adapters/browser-session-token-storage.js';
import { HttpChessService } from './adapters/http-chess-service.js';
import { ChessClock } from './domain/chess-clock.js';
import { createRoomAwaitingBotReply, hasPositionChanged, isBotAboutToReply, isPlayerTurn } from './domain/chess-room.js';
import { PieceSelection } from './domain/piece-selection.js';
import { BoardView } from './ui/board-view.js';
import { ClockView } from './ui/clock-view.js';
import { MoveListView } from './ui/move-list-view.js';
import { findElement as $ } from './ui/page-elements.js';
import { describeRoomStatus, describeTurn } from './ui/room-descriptions.js';

const state = {room:null, busy:false};
const playerSession = new PlayerSession(new BrowserSessionTokenStorage());
const pieceSelection = new PieceSelection();
const chessClock = new ChessClock();
const boardView = new BoardView($('board'), selectSquare);
const clockView = new ClockView($('white-clock'), $('black-clock'));
const moveListView = new MoveListView($('move-list'), $('move-count'));
const chessService = new ChessService(new HttpChessService(() => playerSession.token));

function showMessage(id,text,isError=true) { const el=$(id); el.textContent=text; el.classList.toggle('success',!isError); }
function showScreen(name) {
  $('auth-screen').hidden=name!=='auth'; $('lobby-screen').hidden=name!=='lobby'; $('game-screen').hidden=name!=='game';
  $('account-bar').hidden=name==='auth';
}

let registering=false;
function setAuthMode(create) {
  registering=create;
  $('register-tab').classList.toggle('selected',create); $('login-tab').classList.toggle('selected',!create);
  $('auth-title').textContent=create?'Empieza a jugar':'Qué bueno verte';
  $('auth-subtitle').textContent=create?'Crea tu cuenta en unos segundos.':'Entra con tu cuenta para continuar.';
  $('auth-submit').innerHTML=create?'Crear mi cuenta <span>→</span>':'Entrar en mi cuenta <span>→</span>';
  $('password').autocomplete=create?'new-password':'current-password';
  $('password').value='';
  showMessage('auth-message','');
}
$('login-tab').addEventListener('click',()=>setAuthMode(false));
$('register-tab').addEventListener('click',()=>setAuthMode(true));

$('auth-form').addEventListener('submit',async event=>{
  event.preventDefault(); const button=$('auth-submit'); button.disabled=true;
  showMessage('auth-message',registering?'Creando cuenta…':'Comprobando tus datos…',false);
  try {
    const submitAccount=registering?chessService.register.bind(chessService):chessService.login.bind(chessService);
    const data=await submitAccount($('username').value.trim(),$('password').value);
    playerSession.open(data); enterLobby();
  } catch(error) { showMessage('auth-message',error.message); }
  finally {button.disabled=false;}
});

function enterLobby(){
  $('account-name').textContent=playerSession.player.username; $('welcome-name').textContent=playerSession.player.nickname;
  showScreen('lobby'); refreshRooms();
}

async function createRoom(bot){
  setBusy(true);
  try {
    const room=await chessService.createRoom(Number($('time-control').value),bot);
    showRoom(room);
  } catch(error){showMessage('lobby-message',error.message);}
  finally{setBusy(false);}
}
$('create-room').addEventListener('click',()=>createRoom(false));
$('create-bot').addEventListener('click',()=>createRoom(true));
$('join-room').addEventListener('click',joinRoom);
$('room-code').addEventListener('keydown',event=>{if(event.key==='Enter')joinRoom();});
async function joinRoom(){
  const code=$('room-code').value.trim().toUpperCase(); if(!code){showMessage('lobby-message','Escribe el código de la sala.');return;}
  setBusy(true);
  try { const room=await chessService.joinRoom(code,playerSession.player.nickname); showRoom(room); }
  catch(error){showMessage('lobby-message',error.message);}
  finally{setBusy(false);}
}

async function refreshRooms(){
  if(!playerSession.hasToken()||$('lobby-screen').hidden)return;
  try {
    const rooms=await chessService.listRooms(); const list=$('rooms-list'); list.replaceChildren();
    if(!rooms.length){list.innerHTML='<div class="empty-state">Todavía no hay salas. ¡Crea la primera!</div>';return;}
    for(const room of rooms){
      const row=document.createElement('div');row.className='room-row';
      const info=document.createElement('div');info.className='room-meta';
      const code=document.createElement('strong');code.textContent=room.code;
      const detail=document.createElement('span');detail.textContent=`${room.white}${room.black?` vs ${room.black}`:' · esperando rival'} · ${room.timeControlMinutes} min`;
      info.append(code,detail);
      const button=document.createElement('button');button.className='button button-secondary';button.textContent=room.status==='WAITING'?'Unirse':'Ver';button.onclick=()=>{$('room-code').value=room.code;joinRoom();};
      row.append(info,button);list.append(row);
    }
  } catch(error){if(error.message.includes('sesión')||error.message.includes('Inicia'))logout();else showMessage('lobby-message',error.message);}
}
$('refresh-rooms').addEventListener('click',refreshRooms);

function showRoom(room){
  state.room=room;
  pieceSelection.refresh(room,playerSession.player.nickname);
  chessClock.synchronize(room);
  $('game-code').textContent=room.code;$('white-name').textContent=room.white;$('black-name').textContent=room.black||'Esperando rival';
  $('game-status').textContent=describeRoomStatus(room);
  $('turn-message').textContent=describeTurn(room,playerSession.player.nickname);
  $('turn-message').classList.toggle('error',room.check);
  renderPosition();
  showScreen('game');
}

function renderPosition(){
  boardView.render(state.room.board,pieceSelection);
  moveListView.render(state.room.moves);
  clockView.render(chessClock,state.room);
}
function selectSquare(squareIndex){
  if(!state.room||!isPlayerTurn(state.room,playerSession.player.nickname))return;
  const completedMove=pieceSelection.chooseSquare(state.room,squareIndex);
  boardView.render(state.room.board,pieceSelection);
  if(completedMove)submitMove(completedMove);
}
async function submitMove({sourceSquareName,targetSquareName}){
  const previousRoom=state.room;
  const botIsPlaying=isBotAboutToReply(previousRoom);
  if(botIsPlaying){
    state.room=createRoomAwaitingBotReply(previousRoom,sourceSquareName,targetSquareName);
    state.busy=true;
    chessClock.restartCountdown();
    $('game-status').textContent='El bot está pensando';
    $('turn-message').textContent='El bot está pensando…';
    renderPosition();
  }
  try{showRoom(await chessService.playMove(previousRoom.code,sourceSquareName,targetSquareName));}
  catch(error){
    if(botIsPlaying)showRoom(previousRoom);
    $('turn-message').textContent=error.message;$('turn-message').classList.add('error');
  }
  finally{if(botIsPlaying)state.busy=false;}
}

setInterval(()=>{
  if(!state.room||$('game-screen').hidden||state.room.status!=='ACTIVE')return;
  chessClock.discountElapsedTime(state.room.turn);
  clockView.render(chessClock,state.room);
},1000);

$('copy-code').addEventListener('click',async()=>{if(!state.room)return;try{await navigator.clipboard.writeText(state.room.code);$('copy-code').textContent='Copiado';setTimeout(()=>$('copy-code').textContent='Copiar código',1500);}catch{$('turn-message').textContent=`Código de sala: ${state.room.code}`;}});
$('back-to-lobby').addEventListener('click',()=>{state.room=null;showScreen('lobby');refreshRooms();});
function logout(){playerSession.close();state.room=null;showScreen('auth');}
$('logout').addEventListener('click',logout);
function setBusy(value){state.busy=value;for(const id of ['create-room','create-bot','join-room'])$(id).disabled=value;}

setInterval(()=>{if(!$('lobby-screen').hidden)refreshRooms();},7000);
setInterval(async()=>{
  if(!state.room||$('game-screen').hidden||state.busy)return;
  try{
    const room=await chessService.getRoom(state.room.code);
    if(hasPositionChanged(state.room,room)){showRoom(room);return;}
    chessClock.synchronize(room);
    clockView.render(chessClock,state.room);
  }
  catch(error){$('turn-message').textContent=error.message;}
},2500);

if(playerSession.hasToken()){
  chessService.getCurrentPlayer().then(player=>{playerSession.resumeAs(player);enterLobby();}).catch(()=>{playerSession.close();showScreen('auth');});
} else showScreen('auth');
