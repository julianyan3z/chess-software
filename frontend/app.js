import { ChessService } from './application/chess-service.js';
import { HttpChessService } from './adapters/http-chess-service.js';

const TOKEN_KEY = 'chess.rooms.session';
const symbols = {P:'♙',R:'♖',N:'♘',B:'♗',Q:'♕',K:'♔'};
const state = {token:localStorage.getItem(TOKEN_KEY), player:null, room:null, selected:null, targets:new Set(), whiteMs:0, blackMs:0, lastClock:Date.now(), busy:false};
const $ = id => document.getElementById(id);
const chessService = new ChessService(new HttpChessService(() => state.token));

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
    state.token=data.token; state.player=data.player; localStorage.setItem(TOKEN_KEY,data.token); enterLobby();
  } catch(error) { showMessage('auth-message',error.message); }
  finally {button.disabled=false;}
});

function enterLobby(){
  $('account-name').textContent=state.player.username; $('welcome-name').textContent=state.player.nickname;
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
  try { const room=await chessService.joinRoom(code,state.player.nickname); showRoom(room); }
  catch(error){showMessage('lobby-message',error.message);}
  finally{setBusy(false);}
}

async function refreshRooms(){
  if(!state.token||$('lobby-screen').hidden)return;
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
  const previousSelection=state.selected;
  state.room=room;
  const selectedIndex=previousSelection?squareIndex(previousSelection):-1;
  const selectedPiece=selectedIndex>=0?room.board[selectedIndex]:'';
  const selectedPieceIsMine=selectedPiece&&(room.turn==='WHITE'?selectedPiece[0]==='w':selectedPiece[0]==='b');
  const selectionIsStillValid=previousSelection&&room.status==='ACTIVE'&&room.currentPlayer&&room.currentPlayer.toLowerCase()===state.player.nickname.toLowerCase()&&selectedPieceIsMine;
  state.selected=selectionIsStillValid?previousSelection:null;
  state.targets=selectionIsStillValid?legalTargets(selectedIndex):new Set();
  $('game-code').textContent=room.code;$('white-name').textContent=room.white;$('black-name').textContent=room.black||'Esperando rival';
  $('game-status').textContent=room.status==='WAITING'?'Esperando rival':room.finishReason==='CHECKMATE'?'Jaque mate':room.finishReason==='STALEMATE'?'Tablas':room.status==='FINISHED'?'Partida terminada':room.check?'Jaque':'En curso';
  state.whiteMs=room.whiteTimeMillis;state.blackMs=room.blackTimeMillis;state.lastClock=Date.now();
  updateClockLabels();renderBoard();renderMoves();
  const isMyTurn=room.currentPlayer&&room.currentPlayer.toLowerCase()===state.player.nickname.toLowerCase();
  $('turn-message').textContent=room.status==='WAITING'?'Comparte el código para que se una tu rival.':room.finishMessage|| (room.check?`¡Jaque al rey de ${room.checkedPlayer}!`:isMyTurn?'Te toca mover. Selecciona una pieza.':`Juega ${room.currentPlayer||'tu rival'} (${room.turn==='WHITE'?'blancas':'negras'}).`);
  $('turn-message').classList.toggle('error',room.check);
  showScreen('game');
}

function renderBoard(){
  if(!state.room)return; const board=$('board');board.replaceChildren();
  state.room.board.forEach((piece,index)=>{
    const square=document.createElement('button');square.type='button';square.className=`square ${(Math.floor(index/8)+index%8)%2?'dark':'light'}`;
    const name=squareName(index);
    if(name===state.selected)square.classList.add('selected');
    if(state.targets.has(name))square.classList.add(piece?'capture':'target');
    if(piece){const symbol=document.createElement('span');symbol.className=piece[0]==='w'?'piece-white':'piece-black';symbol.textContent=symbols[piece[1]]||'';square.append(symbol);}
    square.setAttribute('aria-label',`${name}${piece?` ${piece[0]==='w'?'blanca':'negra'} ${piece[1]}`:''}`);
    square.addEventListener('click',()=>selectSquare(index));board.append(square);
  });
}
function selectSquare(index){
  const room=state.room;
  if(!room||room.status!=='ACTIVE'||room.currentPlayer.toLowerCase()!==state.player.nickname.toLowerCase())return;
  const name=squareName(index),piece=room.board[index],mine=piece&&(room.turn==='WHITE'?piece[0]==='w':piece[0]==='b');
  if(!state.selected){if(!mine)return;state.selected=name;state.targets=legalTargets(index);renderBoard();return;}
  if(name===state.selected){state.selected=null;state.targets.clear();renderBoard();return;}
  if(mine){state.selected=name;state.targets=legalTargets(index);renderBoard();return;}
  if(!state.targets.has(name))return;
  const from=state.selected;state.selected=null;state.targets.clear();renderBoard();submitMove(from,name);
}
async function submitMove(from,to){
  const previousRoom=state.room;
  const botIsPlaying=previousRoom.botGame&&previousRoom.turn==='WHITE';
  if(botIsPlaying){
    const board=previousRoom.board.slice(),fromIndex=squareIndex(from),toIndex=squareIndex(to);
    board[toIndex]=board[fromIndex];board[fromIndex]='';
    state.room={...previousRoom,board,moves:[...previousRoom.moves,`${from}${to}`],turn:'BLACK',currentPlayer:previousRoom.black};
    state.busy=true;state.lastClock=Date.now();
    $('game-status').textContent='El bot está pensando';
    $('turn-message').textContent='El bot está pensando…';
    renderBoard();renderMoves();updateClockLabels();
  }
  try{const room=await chessService.playMove(previousRoom.code,from,to);showRoom(room);}
  catch(error){
    if(botIsPlaying)showRoom(previousRoom);
    $('turn-message').textContent=error.message;$('turn-message').classList.add('error');
  }
  finally{if(botIsPlaying)state.busy=false;}
}

function legalTargets(from){
  const board=state.room.board,valid=new Set(),piece=board[from];
  for(let to=0;to<64;to++)if(isLegal(board,from,to,piece)&&keepsKingSafe(board,from,to,piece))valid.add(squareName(to));
  return valid;
}
function isLegal(board,from,to,piece){
  if(from===to||!piece)return false;const target=board[to];
  if(target==='wK'||target==='bK')return false;
  if(target&&target[0]===piece[0])return false;
  const fx=from%8,fy=Math.floor(from/8),tx=to%8,ty=Math.floor(to/8),dx=tx-fx,dy=ty-fy,occupied=!!target;
  switch(piece[1]){
    case'P':{const direction=piece[0]==='w'?-1:1,start=piece[0]==='w'?6:1;
      if(dx===0&&!occupied&&dy===direction)return true;
      if(dx===0&&!occupied&&fy===start&&dy===2*direction&&!board[(fy+direction)*8+fx])return true;
      return Math.abs(dx)===1&&dy===direction&&occupied;}
    case'N':return Math.abs(dx)*Math.abs(dy)===2;
    case'K':return Math.max(Math.abs(dx),Math.abs(dy))===1;
    case'R':if(dx!==0&&dy!==0)return false;break;
    case'B':if(Math.abs(dx)!==Math.abs(dy))return false;break;
    case'Q':if(dx!==0&&dy!==0&&Math.abs(dx)!==Math.abs(dy))return false;break;
    default:return false;
  }
  const sx=Math.sign(dx),sy=Math.sign(dy);let x=fx+sx,y=fy+sy;
  while(x!==tx||y!==ty){if(board[y*8+x])return false;x+=sx;y+=sy;}return true;
}
function keepsKingSafe(board,from,to,piece){
  const next=board.slice();next[to]=piece;next[from]='';
  const king=piece[0]==='w'?'wK':'bK',kingSquare=next.indexOf(king);
  if(kingSquare<0)return false;
  for(let fromIndex=0;fromIndex<64;fromIndex++){
    const attacker=next[fromIndex];
    if(!attacker||attacker[0]===piece[0])continue;
    if(attacksSquare(next,fromIndex,kingSquare,attacker))return false;
  }
  return true;
}
function attacksSquare(board,from,to,piece){
  const dx=to%8-from%8,dy=Math.floor(to/8)-Math.floor(from/8);
  switch(piece[1]){
    case'P':return Math.abs(dx)===1&&dy===(piece[0]==='w'?-1:1);
    case'N':return Math.abs(dx)*Math.abs(dy)===2;
    case'K':return Math.max(Math.abs(dx),Math.abs(dy))===1;
    case'R':if(dx!==0&&dy!==0)return false;break;
    case'B':if(Math.abs(dx)!==Math.abs(dy))return false;break;
    case'Q':if(dx!==0&&dy!==0&&Math.abs(dx)!==Math.abs(dy))return false;break;
    default:return false;
  }
  const sx=Math.sign(dx),sy=Math.sign(dy);let x=from%8+sx,y=Math.floor(from/8)+sy;
  while(x!==to%8||y!==Math.floor(to/8)){if(board[y*8+x])return false;x+=sx;y+=sy;}return true;
}
function squareName(index){return String.fromCharCode(97+index%8)+(8-Math.floor(index/8));}
function squareIndex(name){return (8-Number(name[1]))*8+name.charCodeAt(0)-97;}

function renderMoves(){
  const list=$('move-list');list.replaceChildren();const moves=state.room.moves;
  if(!moves.length){const empty=document.createElement('li');empty.className='empty-state';empty.textContent='Aún no hay movimientos.';list.append(empty);}
  for(let i=0;i<moves.length;i+=2){
    const row=document.createElement('li');const num=document.createElement('span');num.className='move-number';num.textContent=`${Math.floor(i/2)+1}.`;
    const white=document.createElement('span');white.textContent=`${moves[i].slice(0,2)} → ${moves[i].slice(2,4)}`;
    const black=document.createElement('span');black.textContent=moves[i+1]?`${moves[i+1].slice(0,2)} → ${moves[i+1].slice(2,4)}`:'';
    row.append(num,white,black);list.append(row);
  }
  $('move-count').textContent=moves.length;
}
function updateClockLabels(){
  $('white-clock').textContent=formatTime(state.whiteMs);$('black-clock').textContent=formatTime(state.blackMs);
  $('white-clock').classList.toggle('active',state.room?.turn==='WHITE'&&state.room.status==='ACTIVE');
  $('black-clock').classList.toggle('active',state.room?.turn==='BLACK'&&state.room.status==='ACTIVE');
}
function formatTime(ms){const seconds=Math.max(0,Math.floor(ms/1000));return `${String(Math.floor(seconds/60)).padStart(2,'0')}:${String(seconds%60).padStart(2,'0')}`;}
setInterval(()=>{
  if(!state.room||$('game-screen').hidden||state.room.status!=='ACTIVE')return;
  const now=Date.now(),elapsed=now-state.lastClock;state.lastClock=now;
  if(state.room.turn==='WHITE')state.whiteMs=Math.max(0,state.whiteMs-elapsed);else state.blackMs=Math.max(0,state.blackMs-elapsed);
  updateClockLabels();
},1000);

$('copy-code').addEventListener('click',async()=>{if(!state.room)return;try{await navigator.clipboard.writeText(state.room.code);$('copy-code').textContent='Copiado';setTimeout(()=>$('copy-code').textContent='Copiar código',1500);}catch{$('turn-message').textContent=`Código de sala: ${state.room.code}`;}});
$('back-to-lobby').addEventListener('click',()=>{state.room=null;showScreen('lobby');refreshRooms();});
function logout(){localStorage.removeItem(TOKEN_KEY);state.token=null;state.player=null;state.room=null;showScreen('auth');}
$('logout').addEventListener('click',logout);
function setBusy(value){state.busy=value;for(const id of ['create-room','create-bot','join-room'])$(id).disabled=value;}

setInterval(()=>{if(!$('lobby-screen').hidden)refreshRooms();},7000);
setInterval(async()=>{
  if(!state.room||$('game-screen').hidden||state.busy)return;
  try{
    const room=await chessService.getRoom(state.room.code);
    const previous=state.room;
    const positionChanged=room.moves.length!==previous.moves.length
      ||room.status!==previous.status
      ||room.turn!==previous.turn;
    if(positionChanged){showRoom(room);return;}
    state.whiteMs=room.whiteTimeMillis;
    state.blackMs=room.blackTimeMillis;
    state.lastClock=Date.now();
    updateClockLabels();
  }
  catch(error){$('turn-message').textContent=error.message;}
},2500);

if(state.token){
  chessService.getCurrentPlayer().then(player=>{state.player=player;enterLobby();}).catch(()=>{localStorage.removeItem(TOKEN_KEY);state.token=null;showScreen('auth');});
} else showScreen('auth');
