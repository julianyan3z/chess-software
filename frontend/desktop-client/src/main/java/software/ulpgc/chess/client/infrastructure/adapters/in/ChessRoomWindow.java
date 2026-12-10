package software.ulpgc.chess.client.infrastructure.adapters.in;

import software.ulpgc.chess.client.architecture.model.RoomSnapshot;
import software.ulpgc.chess.client.architecture.usecases.ChessClientService;
import software.ulpgc.chess.client.infrastructure.adapters.out.HttpChessServerAdapter.ChessServerException;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Swing UI adapter: displays the board and invokes frontend use cases. */
public final class ChessRoomWindow extends JFrame {
    private static final Color BG = new Color(16, 26, 39), PANEL = new Color(25, 38, 55), FIELD = new Color(17, 28, 41);
    private static final Color INK = new Color(243, 240, 233), MUTED = new Color(163, 175, 191), GOLD = new Color(213, 169, 111);
    private static final Color LIGHT = new Color(237, 229, 215), DARK = new Color(116, 134, 111);
    private static final String[] GLYPHS = {"♟", "♜", "♞", "♝", "♛", "♚"};
    private static final String[] WHITE_GLYPHS = {"♙", "♖", "♘", "♗", "♕", "♔"};

    private final ChessClientService service;
    private final JTextField playerName = new JTextField();
    private final JTextField roomCode = new JTextField();
    private final JComboBox<Integer> timeControl = new JComboBox<>(new Integer[]{3,5,10,30});
    private final JCheckBox playBot = new JCheckBox("Jugar contra el bot");
    private final JLabel connection = new JLabel("● Backend desconectado");
    private final JLabel notice = new JLabel("Escribe tu nombre para crear o unirte a una sala.");
    private final JLabel roomLabel = new JLabel("Sin sala seleccionada");
    private final JLabel turnLabel = new JLabel("Crea o únete a una sala para jugar");
    private final JLabel clockLabel = new JLabel("Tiempo: —");
    private long whiteMillis,blackMillis;
    private long lastClockUpdate;
    private final DefaultListModel<RoomSnapshot> roomsModel = new DefaultListModel<>();
    private final JList<RoomSnapshot> roomsList = new JList<>(roomsModel);
    private final BoardSquareButton[] squares = new BoardSquareButton[64];
    private final JTextArea history = new JTextArea(5, 24);
    private final Timer refreshTimer;
    private RoomSnapshot currentRoom;
    private String selectedSquare;
    private Set<String> legalTargets = Set.of();
    private Set<String> captureTargets = Set.of();

    public ChessRoomWindow(ChessClientService service) {
        super("Chess Rooms · Ajedrez entre amigos");
        this.service = service;
        playerName.setText(System.getProperty("chess.player",""));
        playerName.setEditable(false);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 850));
        setSize(1350, 980);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(22, 18));
        add(header(), BorderLayout.NORTH);
        add(lobby(), BorderLayout.WEST);
        add(gamePanel(), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout()); footer.setOpaque(false); footer.add(notice, BorderLayout.WEST);
        footer.setBorder(new EmptyBorder(0, 22, 18, 22)); notice.setForeground(MUTED);
        add(footer, BorderLayout.SOUTH);
        refreshTimer = new Timer(3000, event -> refresh());
        refreshTimer.start();
        new Timer(1000,event -> updateClockDisplay()).start();
        refresh();
    }

    private JComponent header() {
        JPanel panel = new JPanel(new BorderLayout()); panel.setOpaque(false); panel.setBorder(new EmptyBorder(24, 28, 6, 28));
        JLabel title = new JLabel("♞  Chess Rooms"); title.setForeground(INK); title.setFont(new Font(Font.SERIF, Font.BOLD, 25));
        JLabel subtitle = new JLabel("Crea una sala · comparte el código · elige origen y destino con dos clics"); subtitle.setForeground(MUTED);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 3)); text.setOpaque(false); text.add(title); text.add(subtitle);
        connection.setForeground(new Color(220, 130, 120)); connection.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        panel.add(text, BorderLayout.WEST); panel.add(connection, BorderLayout.EAST); return panel;
    }

    private JComponent lobby() {
        JPanel panel = card(); panel.setPreferredSize(new Dimension(330, 0)); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label("Entrar a jugar", 22, INK)); panel.add(Box.createVerticalStrut(18));
        panel.add(label("Tu nombre", 12, MUTED)); panel.add(Box.createVerticalStrut(6));
        styleField(playerName, "p. ej. Alex"); panel.add(playerName); panel.add(Box.createVerticalStrut(12));
        JPanel settings=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); settings.setOpaque(false);
        timeControl.setSelectedItem(10); settings.add(new JLabel("Minutos:")); settings.add(timeControl);
        playBot.setOpaque(false); playBot.setForeground(INK); settings.add(playBot); panel.add(settings);
        JButton create = button("＋  Crear una sala", true); create.addActionListener(event -> createRoom()); panel.add(create);
        panel.add(Box.createVerticalStrut(22)); panel.add(label("O únete con un código", 12, MUTED)); panel.add(Box.createVerticalStrut(7));
        JPanel joinRow = new JPanel(new BorderLayout(8, 0)); joinRow.setOpaque(false);
        joinRow.setPreferredSize(new Dimension(275, 44)); joinRow.setMinimumSize(new Dimension(275, 44)); joinRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        styleField(roomCode, "ABC123"); roomCode.setColumns(7); roomCode.setPreferredSize(new Dimension(180, 44));
        JButton join = button("Unirme", false); join.addActionListener(event -> joinRoom(roomCode.getText().trim().toUpperCase()));
        join.setPreferredSize(new Dimension(78, 44)); join.setMaximumSize(new Dimension(78, 44));
        joinRow.add(roomCode, BorderLayout.CENTER); joinRow.add(join, BorderLayout.EAST); panel.add(joinRow);
        panel.add(Box.createVerticalStrut(18)); panel.add(label("Código de sala", 11, GOLD));
        JPanel current = new JPanel(new BorderLayout(8, 0)); current.setBackground(FIELD); current.setBorder(new CompoundBorder(new LineBorder(new Color(102, 83, 56)), new EmptyBorder(10, 12, 10, 8)));
        current.setPreferredSize(new Dimension(275, 62)); current.setMinimumSize(new Dimension(275, 62)); current.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        roomLabel.setForeground(INK); roomLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 17));
        JButton copy = new JButton("Copiar"); copy.setFocusable(false); copy.setForeground(GOLD); copy.setBackground(FIELD); copy.setBorderPainted(false);
        copy.addActionListener(event -> copyCode()); current.add(roomLabel, BorderLayout.CENTER); current.add(copy, BorderLayout.EAST); panel.add(Box.createVerticalStrut(7)); panel.add(current);
        panel.add(Box.createVerticalStrut(20)); panel.add(label("Salas disponibles / partidas", 13, INK)); panel.add(Box.createVerticalStrut(7));
        roomsList.setBackground(FIELD); roomsList.setForeground(INK); roomsList.setSelectionBackground(new Color(48, 66, 88)); roomsList.setSelectionForeground(INK);
        roomsList.setCellRenderer((list, value, index, selected, focused) -> {
            JLabel item = new JLabel(value.summary()); item.setOpaque(true); item.setBorder(new EmptyBorder(8, 7, 8, 7));
            item.setBackground(selected ? new Color(48, 66, 88) : FIELD); item.setForeground(selected ? INK : MUTED); item.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11)); return item;
        });
        roomsList.addListSelectionListener(event -> { if (!event.getValueIsAdjusting()) { RoomSnapshot room=roomsList.getSelectedValue(); if(room!=null && room.black()==null) roomCode.setText(room.code()); } });
        roomsList.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount()==2) { RoomSnapshot room=roomsList.getSelectedValue(); if(room!=null) joinRoom(room.code()); } } });
        JScrollPane listScroll = new JScrollPane(roomsList); listScroll.setBorder(new LineBorder(new Color(52, 67, 87))); listScroll.setPreferredSize(new Dimension(270, 210)); panel.add(listScroll);
        return panel;
    }

    private JComponent gamePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12)); panel.setOpaque(false);
        JPanel board = new JPanel(new GridLayout(8, 8)); board.setBorder(new CompoundBorder(new LineBorder(new Color(255,255,255,28)), new EmptyBorder(8,8,8,8)));
        board.setBackground(new Color(41,55,72));
        for (int i=0;i<64;i++) {
            final int squareIndex=i; BoardSquareButton cell=new BoardSquareButton(); cell.setMargin(new Insets(0,0,0,0)); cell.setFocusPainted(false); cell.setBorderPainted(false);
            cell.setOpaque(true); cell.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 54)); cell.setPreferredSize(new Dimension(58,58));
            cell.addActionListener(event -> onSquare(squareIndex)); squares[i]=cell; board.add(cell);
        }
        JPanel wrapper = new JPanel(new GridBagLayout()); wrapper.setOpaque(false); wrapper.add(board); panel.add(wrapper,BorderLayout.CENTER);
        JPanel details=card(); details.setLayout(new BorderLayout(12,6));
        JPanel gameInfo=new JPanel(new BorderLayout()); gameInfo.setOpaque(false);
        turnLabel.setForeground(INK); turnLabel.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13)); gameInfo.add(turnLabel,BorderLayout.WEST);
        clockLabel.setForeground(GOLD); clockLabel.setFont(new Font(Font.MONOSPACED,Font.BOLD,16)); gameInfo.add(clockLabel,BorderLayout.EAST); details.add(gameInfo,BorderLayout.NORTH);
        history.setEditable(false); history.setLineWrap(true); history.setWrapStyleWord(true); history.setBackground(FIELD); history.setForeground(MUTED); history.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        JScrollPane scroll=new JScrollPane(history); scroll.setBorder(new LineBorder(new Color(52,67,87))); scroll.setPreferredSize(new Dimension(450,95)); details.add(scroll,BorderLayout.CENTER);
        panel.add(details,BorderLayout.SOUTH); drawBoard(null); SwingUtilities.invokeLater(() -> drawBoard(null)); return panel;
    }

    private void onSquare(int index) {
        if (currentRoom == null || !"ACTIVE".equals(currentRoom.status())) { setNotice("Necesitas dos jugadores en una sala para mover.", true); return; }
        String name=playerName.getText().trim();
        if (name.isEmpty()) { setNotice("Escribe el nombre con el que entraste a la sala.",true); return; }
        if (currentRoom.currentPlayer()==null || !currentRoom.currentPlayer().equalsIgnoreCase(name)) {
            String side="WHITE".equals(currentRoom.turn())?"blancas":"negras";
            setNotice("Es el turno de "+currentRoom.currentPlayer()+" (piezas "+side+"). Espera a que mueva.",true);
            return;
        }
        String destination = squareName(index);
        if (selectedSquare == null) {
            String piece=currentRoom.board().get(index);
            boolean ownPiece=piece!=null && !piece.isEmpty() && ("WHITE".equals(currentRoom.turn())?piece.startsWith("w"):piece.startsWith("b"));
            if (!ownPiece) { setNotice("Selecciona una de tus piezas; después haz clic en la casilla de destino.",true); return; }
            selectedSquare=destination;
            calculateTargets(index);
            drawBoard(currentRoom);
            setNotice(legalTargets.isEmpty()?"Esa pieza no tiene movimientos disponibles.":"Origen "+destination+" seleccionado. Los puntos muestran los destinos.",false);
            return;
        }
        String from=selectedSquare;
        if (from.equals(destination)) { clearSelection(); drawBoard(currentRoom); return; }
        if (!legalTargets.contains(destination)) {
            String piece=currentRoom.board().get(index);
            boolean ownPiece=piece!=null && !piece.isEmpty() && ("WHITE".equals(currentRoom.turn())?piece.startsWith("w"):piece.startsWith("b"));
            if (ownPiece) { selectedSquare=destination; calculateTargets(index); drawBoard(currentRoom); setNotice("Pieza cambiada. Los puntos muestran sus destinos.",false); }
            else setNotice("Ese destino no es válido. Elige una casilla marcada con un punto.",true);
            return;
        }
        clearSelection(); drawBoard(currentRoom);
        async(() -> service.playMove(currentRoom.code(), name, from, destination), this::showRoom);
    }
    private void createRoom() {
        String name=playerName.getText().trim(); if(name.isEmpty()){setNotice("Escribe tu nombre antes de crear la sala.",true);return;}
        int minutes=(Integer)timeControl.getSelectedItem(); boolean bot=playBot.isSelected();
        async(() -> service.createRoom(name,minutes,bot), room -> {showRoom(room);setNotice(bot?"Partida contra Chess Bot iniciada.":"Comparte el código para que se una tu rival.",false);refreshRooms();});
    }
    private void joinRoom(String code) {
        String name=playerName.getText().trim(); if(name.isEmpty()){setNotice("Escribe tu nombre antes de unirte.",true);return;}
        if(code.isBlank()){setNotice("Escribe o selecciona un código de sala.",true);return;}
        async(() -> {
            RoomSnapshot room = service.getRoom(code);
            return room.black()==null ? service.joinRoom(code,name) : room;
        }, room -> {showRoom(room);setNotice("Sala "+room.code()+" abierta.",false);refreshRooms();});
    }
    private void refresh() {
        refreshRooms();
        if(currentRoom!=null) async(() -> service.getRoom(currentRoom.code()), this::showRoom);
    }
    private void refreshRooms() {
        async(service::listRooms, rooms -> {
            String selected=currentRoom==null?null:currentRoom.code(); roomsModel.clear();
            for(RoomSnapshot room:rooms) { roomsModel.addElement(room); if(room.code().equals(selected)) roomsList.setSelectedValue(room,true); }
            connection.setText("● Backend conectado"); connection.setForeground(new Color(128,189,145));
        });
    }
    private void showRoom(RoomSnapshot room) {
        if (currentRoom!=null && !currentRoom.moves().equals(room.moves())) clearSelection();
        currentRoom=room; roomCode.setText(room.code()); roomLabel.setText(room.code()+"  "+room.status());
        whiteMillis=room.whiteTimeMillis(); blackMillis=room.blackTimeMillis(); lastClockUpdate=System.currentTimeMillis();
        clockLabel.setText("Blancas "+formatTime(whiteMillis)+"  ·  Negras "+formatTime(blackMillis));
        String turn="WHITE".equals(room.turn())?"blancas":"negras";
        turnLabel.setText((room.check()?"JAQUE a "+room.checkedPlayer()+"  ·  ":"")+room.status()+"  ·  "+(room.currentPlayer()==null?"":room.currentPlayer()+" juega con piezas "+turn));
        StringBuilder text=new StringBuilder();
        for(int i=0;i<room.moves().size();i++) text.append(i+1).append(".  ").append(room.moves().get(i),0,2).append(" → ").append(room.moves().get(i),2,4).append('\n');
        history.setText(text.toString()); drawBoard(room);
        if(room.check()) setNotice("¡Jaque! El rey de "+room.checkedPlayer()+" está amenazado.",true);
        else if(room.black()!=null && "ACTIVE".equals(room.status())) setNotice(room.white()+" vs "+room.black()+" · Sala "+room.code(),false);
    }
    private void updateClockDisplay() {
        if(currentRoom==null || !"ACTIVE".equals(currentRoom.status())) return;
        long now=System.currentTimeMillis(),elapsed=now-lastClockUpdate; lastClockUpdate=now;
        if("WHITE".equals(currentRoom.turn())) whiteMillis=Math.max(0,whiteMillis-elapsed); else blackMillis=Math.max(0,blackMillis-elapsed);
        clockLabel.setText("Blancas "+formatTime(whiteMillis)+"  ·  Negras "+formatTime(blackMillis));
    }
    private static String formatTime(long millis) { long seconds=Math.max(0,millis/1000); return String.format("%02d:%02d",seconds/60,seconds%60); }
    private void drawBoard(RoomSnapshot room) {
        List<String> pieces=room==null?initialBoard():room.board();
        for(int i=0;i<64;i++) {
            BoardSquareButton cell=squares[i]; String piece=i<pieces.size()?pieces.get(i):""; int row=i/8,col=i%8; String square=squareName(i);
            cell.setBackground((row+col)%2==0?LIGHT:DARK); cell.setPiece(piece);
            cell.setLegalTarget(legalTargets.contains(square),captureTargets.contains(square));
            cell.setBorder(selectedSquare!=null&&squareName(i).equals(selectedSquare)?new LineBorder(GOLD,4):new EmptyBorder(0,0,0,0));
            cell.setToolTipText(squareName(i));
        }
    }

    private void calculateTargets(int source) {
        String[] board=currentRoom.board().toArray(String[]::new);
        Set<String> targets=new LinkedHashSet<>(), captures=new LinkedHashSet<>();
        for(int target=0;target<64;target++) if(isLegalDestination(board,source,target)) {
            String name=squareName(target); targets.add(name); if(!board[target].isEmpty()) captures.add(name);
        }
        legalTargets=Set.copyOf(targets); captureTargets=Set.copyOf(captures);
    }

    private static boolean isLegalDestination(String[] board,int from,int to) {
        if(from==to) return false;
        String piece=board[from], target=board[to];
        if(piece==null || piece.isEmpty() || (target!=null && !target.isEmpty() && piece.charAt(0)==target.charAt(0))) return false;
        int fx=from%8, fy=from/8, tx=to%8, ty=to/8, dx=tx-fx, dy=ty-fy;
        boolean occupied=target!=null && !target.isEmpty();
        switch(piece.charAt(1)) {
            case 'P':
                int direction=piece.charAt(0)=='w'?-1:1, start=piece.charAt(0)=='w'?6:1;
                if(dx==0 && !occupied && dy==direction) return true;
                if(dx==0 && !occupied && fy==start && dy==2*direction && board[(fy+direction)*8+fx].isEmpty()) return true;
                return Math.abs(dx)==1 && dy==direction && occupied;
            case 'N': return Math.abs(dx)*Math.abs(dy)==2;
            case 'K': return Math.max(Math.abs(dx),Math.abs(dy))==1;
            case 'R': if(dx!=0 && dy!=0) return false; break;
            case 'B': if(Math.abs(dx)!=Math.abs(dy)) return false; break;
            case 'Q': if(dx!=0 && dy!=0 && Math.abs(dx)!=Math.abs(dy)) return false; break;
            default: return false;
        }
        int sx=Integer.signum(dx), sy=Integer.signum(dy), x=fx+sx, y=fy+sy;
        while(x!=tx || y!=ty) { if(!board[y*8+x].isEmpty()) return false; x+=sx; y+=sy; }
        return true;
    }

    private void clearSelection() { selectedSquare=null; legalTargets=Set.of(); captureTargets=Set.of(); }
    private static List<String> initialBoard() {
        String[] board = new String[64]; java.util.Arrays.fill(board, "");
        String[] back = {"R","N","B","Q","K","B","N","R"};
        for (int file=0;file<8;file++) {
            board[file]="b"+back[file]; board[8+file]="bP";
            board[48+file]="wP"; board[56+file]="w"+back[file];
        }
        return List.of(board);
    }
    private static String glyph(String piece) {
        if(piece==null||piece.length()<2)return ""; String kind=piece.substring(1,2); String[] kinds={"P","R","N","B","Q","K"};
        for(int i=0;i<kinds.length;i++) if(kinds[i].equals(kind)) return GLYPHS[i]; return "";
    }
    private static String squareName(int index) { return ""+(char)('a'+index%8)+(8-index/8); }
    private void copyCode() {
        if(currentRoom==null)return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(currentRoom.code()),null);
        setNotice("Código copiado: "+currentRoom.code(),false);
    }
    private <T> void async(Supplier<T> action,Consumer<T> success) {
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground(){return action.get();}
            @Override protected void done(){try{success.accept(get());connection.setText("● Backend conectado");connection.setForeground(new Color(128,189,145));}
                catch(Exception e){Throwable cause=e.getCause()==null?e:e.getCause();setNotice(cause.getMessage()==null?"No se pudo completar la petición.":cause.getMessage(),true);
                    boolean reachable=cause instanceof ChessServerException serverError && serverError.status()!=0;
                    connection.setText(reachable?"● Backend conectado":"● Backend desconectado");
                    connection.setForeground(reachable?new Color(128,189,145):new Color(220,130,120));}}
        }.execute();
    }
    private void setNotice(String message,boolean error){notice.setText(message);notice.setForeground(error?new Color(240,148,139):MUTED);}
    private JPanel card(){JPanel panel=new JPanel();panel.setBackground(PANEL);panel.setBorder(new CompoundBorder(new LineBorder(new Color(255,255,255,20)),new EmptyBorder(18,18,18,18)));return panel;}
    private static JLabel label(String text,int size,Color color){JLabel label=new JLabel(text);label.setFont(new Font(Font.SANS_SERIF,Font.BOLD,size));label.setForeground(color);label.setAlignmentX(Component.LEFT_ALIGNMENT);return label;}
    private static JButton button(String text,boolean primary){JButton button=new JButton(text);button.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13));button.setFocusPainted(false);button.setBorder(new EmptyBorder(10,12,10,12));button.setBackground(primary?GOLD:new Color(48,66,88));button.setForeground(primary?new Color(24,32,42):INK);button.setAlignmentX(Component.LEFT_ALIGNMENT);return button;}
    private static void styleField(JTextField field,String placeholder){field.setToolTipText(placeholder);field.setBackground(FIELD);field.setForeground(INK);field.setCaretColor(INK);field.setBorder(new CompoundBorder(new LineBorder(new Color(52,67,87)),new EmptyBorder(9,10,9,10)));field.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));field.setAlignmentX(Component.LEFT_ALIGNMENT);}

    private static final class BoardSquareButton extends JButton {
        private String piece="";
        private boolean legalTarget, captureTarget;
        void setPiece(String piece) { this.piece=piece==null?"":piece; repaint(); }
        void setLegalTarget(boolean legalTarget,boolean captureTarget) { this.legalTarget=legalTarget; this.captureTarget=captureTarget; repaint(); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(legalTarget) {
                int diameter=captureTarget?getWidth()-18:Math.max(14,getWidth()/5);
                int x=(getWidth()-diameter)/2, y=(getHeight()-diameter)/2;
                if(captureTarget) { g.setColor(new Color(190,72,61,210)); g.setStroke(new BasicStroke(4f)); g.drawOval(x,y,diameter,diameter); }
                else { g.setColor(new Color(34,48,57,105)); g.fillOval(x,y,diameter,diameter); }
            }
            String symbol=glyph(piece);
            if(!symbol.isEmpty()) {
                GlyphVector vector=getFont().createGlyphVector(g.getFontRenderContext(),symbol);
                Rectangle2D bounds=vector.getVisualBounds();
                float x=(float)((getWidth()-bounds.getWidth())/2-bounds.getX());
                float y=(float)((getHeight()-bounds.getHeight())/2-bounds.getY());
                Shape shape=vector.getOutline(x,y);
                if(piece.startsWith("w")) {
                    g.setColor(new Color(34,43,49)); g.setStroke(new BasicStroke(2.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND)); g.draw(shape);
                    g.setColor(new Color(255,255,255)); g.fill(shape);
                } else { g.setColor(new Color(27,36,43)); g.fill(shape); }
            }
            g.dispose();
        }
    }
}
