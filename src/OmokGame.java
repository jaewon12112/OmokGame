package Omok;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.io.*;
import javax.sound.sampled.*;
import javax.swing.Timer;
// ============================================================
// 메인 클래스
// ============================================================
public class OmokGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}
// ============================================================
// MainFrame
// ============================================================
class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GamePanel gamePanel;
    public MainFrame() {
        setTitle("오목조목 - 폭죽이 터지는 독창적인 오목게임");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(new StartScreen(this), "START");
        add(mainPanel);
        setVisible(true);
    }
    public void showGameScreen() {
        gamePanel = new GamePanel(this);
        mainPanel.add(gamePanel, "GAME");
        cardLayout.show(mainPanel, "GAME");
    }
    public void showStartScreen() {
        cardLayout.show(mainPanel, "START");
    }
}
// ============================================================
// ClickSound
// ============================================================
class ClickSound {
    private Clip clip;
    public ClickSound(String pathName) {
        load(pathName);
    }
    private void load(String pathName) {
        try {
            clip = AudioSystem.getClip();
            AudioInputStream ais =
                    AudioSystem.getAudioInputStream(new File(pathName));
            clip.open(ais);
            ais.close();
        } catch (Exception e) {
            System.err.println("사운드 로드 실패: " + pathName);
        }
    }
    public void playOnce() {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }
    public void addTo(AbstractButton b) {
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                playOnce();
            }
        });
    }
}
// ============================================================
// StartScreen
// ============================================================
class StartScreen extends JPanel {
    private MainFrame mainFrame;
    private JComboBox<String> themeSelector;
    private JTextField player1Field, player2Field;
    private JComboBox<String> gameModeSelector;
    private JComboBox<String> aiDifficultySelector;
    public StartScreen(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(139, 90, 43));
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel,
                BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel("오목조목");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD,
                72));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subTitleLabel = new JLabel("폭죽이 터지는 특별한 오목 게임");
        subTitleLabel.setFont(new Font("맑은 고딕", Font.PLAIN,
                24));
        subTitleLabel.setForeground(new Color(255, 215, 0));
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0,
                20)));
        titlePanel.add(subTitleLabel);
        titlePanel.add(Box.createVerticalGlue());
        JPanel settingsPanel = new JPanel();
        settingsPanel.setOpaque(false);
        settingsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        JLabel themeLabel = new JLabel("테마 선택:");
        themeLabel.setFont(new Font("맑은 고딕", Font.BOLD,
                16));
        themeLabel.setForeground(Color.WHITE);
        themeSelector = new JComboBox<>(new String[]{"클래식",
                    "모던", "다크"});
        themeSelector.setFont(new Font("맑은 고딕", Font.PLAIN,
                14));
        gbc.gridx = 0; gbc.gridy = 0;
        settingsPanel.add(themeLabel, gbc);
        gbc.gridx = 1;
        settingsPanel.add(themeSelector, gbc);
        JLabel gameModeLabel = new JLabel("게임 모드:");
        gameModeLabel.setFont(new Font("맑은 고딕", Font.BOLD,
                16));
        gameModeLabel.setForeground(Color.WHITE);
        gameModeSelector = new JComboBox<>(new String[]{"2인대전", "AI 대전"});
        gameModeSelector.setFont(new Font("맑은 고딕",
                Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        settingsPanel.add(gameModeLabel, gbc);
        gbc.gridx = 1;
        settingsPanel.add(gameModeSelector, gbc);
        JLabel aiDifficultyLabel = new JLabel("AI 난이도:");
        aiDifficultyLabel.setFont(new Font("맑은 고딕",
                Font.BOLD, 16));
        aiDifficultyLabel.setForeground(Color.WHITE);
        aiDifficultySelector = new JComboBox<>(new String[]
                {"하 (쉬움)", "중 (보통)", "상 (어려움)"});
        aiDifficultySelector.setFont(new Font("맑은 고딕",
                Font.PLAIN, 14));
        aiDifficultySelector.setEnabled(false);
        gbc.gridx = 0; gbc.gridy = 2;
        settingsPanel.add(aiDifficultyLabel, gbc);
        gbc.gridx = 1;
        settingsPanel.add(aiDifficultySelector, gbc);
        gameModeSelector.addActionListener(e -> {
            boolean isAIMode =
                    gameModeSelector.getSelectedIndex() == 1;
            aiDifficultySelector.setEnabled(isAIMode);
            player2Field.setEnabled(!isAIMode);
        });
        JLabel p1Label = new JLabel("플레이어 1 (흑):");
        p1Label.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        p1Label.setForeground(Color.WHITE);
        player1Field = new JTextField("플레이어1", 15);
        gbc.gridx = 0; gbc.gridy = 3;
        settingsPanel.add(p1Label, gbc);
        gbc.gridx = 1;
        settingsPanel.add(player1Field, gbc);
        JLabel p2Label = new JLabel("플레이어 2 (백):");
        p2Label.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        p2Label.setForeground(Color.WHITE);
        player2Field = new JTextField("플레이어2", 15);
        gbc.gridx = 0; gbc.gridy = 4;
        settingsPanel.add(p2Label, gbc);
        gbc.gridx = 1;
        settingsPanel.add(player2Field, gbc);
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints btnGbc = new
                GridBagConstraints();
        btnGbc.insets = new Insets(10, 0, 10, 0);
        JButton startButton = createStyledButton("게임 시작");
        JButton rankingButton = createStyledButton("오목 랭킹");
        JButton replayButton = createStyledButton("리플레이");
        JButton achievementButton = createStyledButton("업적보기");
        JButton exitButton = createStyledButton("종료");
        startButton.addActionListener(e -> {
            GameSettings.theme = (String)
                    themeSelector.getSelectedItem();
            GameSettings.player1Name =
                    player1Field.getText().trim();
            GameSettings.player2Name =
                    player2Field.getText().trim();
            GameSettings.isAIMode =
                    (gameModeSelector.getSelectedIndex() == 1);
            GameSettings.aiDifficulty =
                    aiDifficultySelector.getSelectedIndex();
            if (GameSettings.player1Name.isEmpty())
                    GameSettings.player1Name = "플레이어1";
            if (GameSettings.player2Name.isEmpty())
                    GameSettings.player2Name = "AI";
            if (GameSettings.isAIMode) {
                GameSettings.player2Name = "AI";
            }
            mainFrame.showGameScreen();
        });
        rankingButton.addActionListener(e ->
        showRankingDialog());
        replayButton.addActionListener(e ->
        showReplayDialog());
        achievementButton.addActionListener(e ->
        showAchievementsDialog());
        exitButton.addActionListener(e -> System.exit(0));
        btnGbc.gridy = 0; buttonPanel.add(startButton,
                btnGbc);
        btnGbc.gridy = 1; buttonPanel.add(rankingButton,
                btnGbc);
        btnGbc.gridy = 2; buttonPanel.add(replayButton,
                btnGbc);
        btnGbc.gridy = 3; buttonPanel.add(achievementButton,
                btnGbc);
        btnGbc.gridy = 4; buttonPanel.add(exitButton,
                btnGbc);
        add(titlePanel, BorderLayout.CENTER);
        add(settingsPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    private JButton createStyledButton(String text) {
        ClickSound clickSound = new ClickSound("sounds/ButtonClick.wav");
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(250, 60));
        button.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        button.setBackground(new Color(34, 34, 34));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clickSound.addTo(button);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(255, 140,
                        0));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(34, 34, 34));
            }
        });
        return button;
    }
    private void showRankingDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 오목 랭킹 ===\n\n");
        for (PlayerStats player :
        GameStats.getPlayerRankings()) {
            sb.append(String.format("이름: %s\n",
                    player.name));
            sb.append(String.format(" 승리 횟수: %d회 (흑: %d,백: %d)\n",
                    player.totalWins, player.blackWins,
                    player.whiteWins));
            sb.append(String.format(" 최대 연승: %d연승\n\n",
                    player.maxStreak));
        }
        if (GameStats.getPlayerRankings().isEmpty()) {
            sb.append("아직 기록이 없습니다.");
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "오목 랭킹", JOptionPane.INFORMATION_MESSAGE);
    }
    private void showReplayDialog() {
        List<String> replayFiles =
                ReplayManager.getReplayList();
        if (replayFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "저장된 리플레이가 없습니다.", "리플레이",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] options = replayFiles.toArray(new
                String[0]);
        String selected = (String)
                JOptionPane.showInputDialog(this,
                "재생할 리플레이를 선택하세요:", "리플레이 선택",
                JOptionPane.QUESTION_MESSAGE, null, options,
                options[0]);
        if (selected != null) {
            ReplayManager.loadAndPlay(selected, mainFrame);
        }
    }
    private void showAchievementsDialog() {
        StringBuilder sb = new StringBuilder();
        for (String achievement :
        AchievementManager.getUnlockedAchievements()) {
            sb.append("[완료]").append(achievement).append("\n");
        }
        if
                (AchievementManager.getUnlockedAchievements().isEmpty()) {
            sb.append("아직 달성한 업적이 없습니다.");
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "업적", JOptionPane.INFORMATION_MESSAGE);
    }
}
// ============================================================
// GameSettings
// ============================================================
class GameSettings {
    static String theme = "클래식";
    static String player1Name = "플레이어1";
    static String player2Name = "플레이어2";
    static boolean soundEnabled = true;
    static int timeLimit = 30;
    static boolean isAIMode = false;
    static int aiDifficulty = 1;
}
// ============================================================
// PlayerStats
// ============================================================
class PlayerStats {
    String name;
    int totalWins;
    int blackWins;
    int whiteWins;
    int maxStreak;
    public PlayerStats(String name) {
        this.name = name;
        this.totalWins = 0;
        this.blackWins = 0;
        this.whiteWins = 0;
        this.maxStreak = 0;
    }
}
// ============================================================
// GameStats
// ============================================================
class GameStats {
    static int totalGames = 0;
    static int blackWins = 0;
    static int whiteWins = 0;
    static long totalGameTime = 0;
    static int consecutiveWins = 0;
    static int maxConsecutiveWins = 0;
    static String lastWinner = "";
    static String blackPlayerName = "";
    static String whitePlayerName = "";
    private static Map<String, PlayerStats> playerStatsMap =
            new HashMap<>();
    static void recordWin(boolean isBlack, long gameTime,
            String blackName, String whiteName) {
        totalGames++;
        totalGameTime += gameTime;
        blackPlayerName = blackName;
        whitePlayerName = whiteName;
        String winner = isBlack ? blackName : whiteName;
        if (!playerStatsMap.containsKey(winner)) {
            playerStatsMap.put(winner, new
                    PlayerStats(winner));
        }
        PlayerStats stats = playerStatsMap.get(winner);
        stats.totalWins++;
        if (isBlack) {
            blackWins++;
            stats.blackWins++;
            if (lastWinner.equals("black")) {
                consecutiveWins++;
            } else {
                consecutiveWins = 1;
                lastWinner = "black";
            }
        } else {
            whiteWins++;
            stats.whiteWins++;
            if (lastWinner.equals("white")) {
                consecutiveWins++;
            } else {
                consecutiveWins = 1;
                lastWinner = "white";
            }
        }
        if (consecutiveWins > maxConsecutiveWins) {
            maxConsecutiveWins = consecutiveWins;
        }
        if (consecutiveWins > stats.maxStreak) {
            stats.maxStreak = consecutiveWins;
        }
        AchievementManager.checkAchievements();
    }
    static double getAverageGameTime() {
        return totalGames == 0 ? 0 : (totalGameTime /
                (double) totalGames) / 1000.0;
    }
    static List<PlayerStats> getPlayerRankings() {
        List<PlayerStats> rankings = new
                ArrayList<>(playerStatsMap.values());
        rankings.sort((a, b) -> Integer.compare(b.totalWins,
                a.totalWins));
        return rankings;
    }
}
// ============================================================
// ReplayManager
// ============================================================
class ReplayManager {
    private static final String REPLAY_DIR = "replays/";
    static {
        new File(REPLAY_DIR).mkdirs();
    }
    static void saveReplay(List<Point> moves, String
            blackName, String whiteName, boolean blackWon) {
        try {
            String timestamp = new
                    java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new
                    Date());
            String filename = REPLAY_DIR + timestamp + "_" +
                    blackName + "_vs_" + whiteName + ".replay";
            PrintWriter writer = new PrintWriter(new
                    FileWriter(filename));
            writer.println(blackName);
            writer.println(whiteName);
            writer.println(blackWon ? "1" : "0");
            for (Point move : moves) {
                writer.println(move.x + "," + move.y);
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    static List<String> getReplayList() {
        File dir = new File(REPLAY_DIR);
        File[] files = dir.listFiles((d, name) ->
        name.endsWith(".replay"));
        List<String> replayNames = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                replayNames.add(file.getName());
            }
        }
        return replayNames;
    }
    static void loadAndPlay(String filename, MainFrame
            mainFrame) {
        try {
            BufferedReader reader = new BufferedReader(new
                    FileReader(REPLAY_DIR + filename));
            String blackName = reader.readLine();
            String whiteName = reader.readLine();
            String winner = reader.readLine();
            List<Point> moves = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                moves.add(new
                        Point(Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1])));
            }
            reader.close();
            new ReplayViewer(moves, blackName, whiteName);
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                    "리플레이 로드 실패: " + e.getMessage(),
                    "오류", JOptionPane.ERROR_MESSAGE);
        }
    }
}
// ============================================================
// ReplayViewer (흑백 표시 수정)
// ============================================================
class ReplayViewer extends JFrame {
    private List<Point> moves;
    private int currentMove = 0;
    private ReplayBoardPanel replayBoard;
    private int[][] board;
    private JButton prevButton, nextButton, playButton;
    private JLabel moveLabel;
    private Timer autoPlayTimer;
    private static final int BOARD_SIZE = 15;
    public ReplayViewer(List<Point> moves, String blackName,
            String whiteName) {
        this.moves = moves;
        this.board = new int[BOARD_SIZE][BOARD_SIZE];
        setTitle("리플레이: " + blackName + " vs " +
                whiteName);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        replayBoard = new ReplayBoardPanel(board);
        JPanel controlPanel = new JPanel();
        prevButton = new JButton("◀ 이전");
        nextButton = new JButton("다음 ▶");
        playButton = new JButton("▶ 자동재생");
        moveLabel = new JLabel("0 / " + moves.size() + "수");
        moveLabel.setFont(new Font("맑은 고딕", Font.BOLD,
                16));
        prevButton.addActionListener(e ->
        showPreviousMove());
        nextButton.addActionListener(e -> showNextMove());
        playButton.addActionListener(e -> toggleAutoPlay());
        controlPanel.add(prevButton);
        controlPanel.add(moveLabel);
        controlPanel.add(nextButton);
        controlPanel.add(playButton);
        add(replayBoard, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);
        updateButtons();
        setVisible(true);
    }
    private void showPreviousMove() {
        if (currentMove > 0) {
            currentMove--;
            rebuildBoard();
            updateButtons();
        }
    }
    private void showNextMove() {
        if (currentMove < moves.size()) {
            Point move = moves.get(currentMove);
            // 흑백 교대로 표시 (0번째=흑, 1번째=백, ...)
            board[move.x][move.y] = (currentMove % 2 == 0) ?
                    1 : 2;
            currentMove++;
            replayBoard.repaint();
            updateButtons();
        }
    }
    private void rebuildBoard() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < currentMove; i++) {
            Point move = moves.get(i);
            board[move.x][move.y] = (i % 2 == 0) ? 1 : 2;
        }
        replayBoard.setBoard(board);
        replayBoard.repaint();
    }
    private void toggleAutoPlay() {
        if (autoPlayTimer != null &&
                autoPlayTimer.isRunning()) {
            autoPlayTimer.stop();
            playButton.setText("▶ 자동재생");
        } else {
            playButton.setText("■ 정지");
            autoPlayTimer = new Timer(1000, e -> {
                if (currentMove < moves.size()) {
                    showNextMove();
                } else {
                    autoPlayTimer.stop();
                    playButton.setText("▶ 자동재생");
                }
            });
            autoPlayTimer.start();
        }
    }
    private void updateButtons() {
        moveLabel.setText(currentMove + " / " + moves.size()
                + " 수");
        prevButton.setEnabled(currentMove > 0);
        nextButton.setEnabled(currentMove < moves.size());
    }
}
// ============================================================
// ReplayBoardPanel (리플레이 전용 보드)
// ============================================================
class ReplayBoardPanel extends JPanel {
    private static final int CELL_SIZE = 35;
    private static final int BOARD_SIZE = 15;
    private static final int MARGIN = 40;
    private int[][] board;
    public ReplayBoardPanel(int[][] board) {
        this.board = board;
        setPreferredSize(new Dimension(
                BOARD_SIZE * CELL_SIZE + MARGIN * 2,
                BOARD_SIZE * CELL_SIZE + MARGIN * 2
                ));
        setBackground(new Color(220, 179, 92));
    }
    public void setBoard(int[][] board) {
        this.board = board;
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        drawGrid(g2d);
        drawStones(g2d);
    }
    private void drawGrid(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < BOARD_SIZE; i++) {
            g.drawLine(MARGIN, MARGIN + i * CELL_SIZE,
                    MARGIN + (BOARD_SIZE - 1) * CELL_SIZE,
                    MARGIN + i * CELL_SIZE);
            g.drawLine(MARGIN + i * CELL_SIZE, MARGIN,
                    MARGIN + i * CELL_SIZE, MARGIN +
                    (BOARD_SIZE - 1) * CELL_SIZE);
        }
        int[] starPoints = {3, 7, 11};
        for (int row : starPoints) {
            for (int col : starPoints) {
                g.fillOval(MARGIN + col * CELL_SIZE - 3,
                        MARGIN + row * CELL_SIZE - 3, 6, 6);
            }
        }
    }
    private void drawStones(Graphics2D g) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (board[row][col] != 0) {
                    int x = MARGIN + col * CELL_SIZE;
                    int y = MARGIN + row * CELL_SIZE;
                    if (board[row][col] == 1) { // 흑돌
                        GradientPaint gp = new GradientPaint(
                                x - 15, y - 15, new Color(50, 50, 50),
                                x, y, Color.BLACK
                                );
                        g.setPaint(gp);
                        g.fillOval(x - 15, y - 15, 30, 30);
                        g.setColor(new Color(80, 80, 80));
                        g.fillOval(x - 12, y - 12, 8, 8);
                    } else { // 백돌
                        GradientPaint gp = new GradientPaint(
                                x - 15, y - 15, Color.WHITE,
                                x, y, new Color(230, 230, 230)
                                );
                        g.setPaint(gp);
                        g.fillOval(x - 15, y - 15, 30, 30);
                        g.setColor(Color.LIGHT_GRAY);
                        g.fillOval(x - 12, y - 12, 8, 8);
                        g.setColor(Color.BLACK);
                        g.drawOval(x - 15, y - 15, 30, 30);
                    }
                }
            }
        }
    }
}
// ============================================================
// AchievementManager
// ============================================================
class AchievementManager {
    private static Set<String> unlockedAchievements = new
            HashSet<>();
    static void checkAchievements() {
        if (GameStats.totalGames == 1) unlockAchievement("첫승리");
        if (GameStats.totalGames == 10)
                unlockAchievement("10게임 달성");
        if (GameStats.consecutiveWins == 3)
                unlockAchievement("3연승");
        if (GameStats.consecutiveWins == 5)
                unlockAchievement("5연승 마스터");
        if (GameStats.consecutiveWins == 10)
                unlockAchievement("10연승 레전드");
    }
    static void unlockAchievement(String name) {
        if (!unlockedAchievements.contains(name)) {
            unlockedAchievements.add(name);
        }
    }
    static Set<String> getUnlockedAchievements() {
        return new HashSet<>(unlockedAchievements);
    }
}
// ============================================================
// AI 클래스들 (지능 향상)
// ============================================================
interface OmokAI {
    Point getNextMove(int[][] board, boolean isBlackTurn);
}
// 하 난이도: 방어 30% + 공격 30% + 랜덤 40%
class EasyAI implements OmokAI {
    private Random rand = new Random();
    @Override
    public Point getNextMove(int[][] board, boolean
            isBlackTurn) {
        int myStone = isBlackTurn ? 2 : 1;
        int opponentStone = isBlackTurn ? 1 : 2;
        // 30% 확률로 상대 4목 막기
        if (rand.nextDouble() < 0.3) {
            Point blockFour = findPattern(board,
                    opponentStone, 4);
            if (blockFour != null) return blockFour;
        }
        // 30% 확률로 내 3목 만들기
        if (rand.nextDouble() < 0.3) {
            Point myThree = findPattern(board, myStone, 3);
            if (myThree != null) return myThree;
        }
        // 나머지는 중앙 근처 랜덤
        return findCenterRandomMove(board);
    }
    private Point findPattern(int[][] board, int stone, int
            targetCount) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = stone;
                    if (countMaxInLine(board, i, j, stone)
                            >= targetCount) {
                        board[i][j] = 0;
                        return new Point(i, j);
                    }
                    board[i][j] = 0;
                }
            }
        }
        return null;
    }
    private Point findCenterRandomMove(int[][] board) {
        int center = board.length / 2;
        List<Point> candidates = new ArrayList<>();
        for (int r = 2; r <= 5; r++) {
            for (int i = center - r; i <= center + r; i++) {
                for (int j = center - r; j <= center + r; j++) {
                    if (i >= 0 && i < board.length && j >= 0
                            && j < board.length && board[i][j] == 0) {
                        candidates.add(new Point(i, j));
                    }
                }
            }
            if (!candidates.isEmpty()) break;
        }
        return candidates.isEmpty() ? new Point(center,
                center) :
        candidates.get(rand.nextInt(candidates.size()));
    }
    private int countMaxInLine(int[][] board, int row, int
            col, int stone) {
        int[][] dirs = {{0,1}, {1,0}, {1,1}, {1,-1}};
        int maxCount = 0;
        for (int[] dir : dirs) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int r = row + dir[0] * i, c = col + dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            for (int i = 1; i < 5; i++) {
                int r = row - dir[0] * i, c = col - dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            maxCount = Math.max(maxCount, count);
        }
        return maxCount;
    }
}
// 중 난이도: 전략적 우선순위 + 열린3목/닫힌3목 구분
class NormalAI implements OmokAI {
    @Override
    public Point getNextMove(int[][] board, boolean
            isBlackTurn) {
        int myStone = isBlackTurn ? 2 : 1;
        int opponentStone = isBlackTurn ? 1 : 2;
        // 1. 내가 이길 수 있으면 승리
        Point winMove = findBestMove(board, myStone, 5);
        if (winMove != null) return winMove;
        // 2. 상대 4목 막기
        Point blockFour = findBestMove(board, opponentStone,
                4);
        if (blockFour != null) return blockFour;
        // 3. 내 4목 만들기
        Point myFour = findBestMove(board, myStone, 4);
        if (myFour != null) return myFour;
        // 4. 상대 3목 막기 (열린3목 우선)
        Point blockThree = findOpenThree(board,
                opponentStone);
        if (blockThree != null) return blockThree;
        // 5. 내 3목 만들기
        Point myThree = findBestMove(board, myStone, 3);
        if (myThree != null) return myThree;
        // 6. 평가 함수 기반
        return findBestMoveByEvaluation(board, myStone,
                opponentStone);
    }
    private Point findBestMove(int[][] board, int stone, int
            targetCount) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = stone;
                    int count = countMaxInLine(board, i, j,
                            stone);
                    board[i][j] = 0;
                    if (count >= targetCount) {
                        return new Point(i, j);
                    }
                }
            }
        }
        return null;
    }
    private Point findOpenThree(int[][] board, int stone) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = stone;
                    if (countMaxInLine(board, i, j, stone)
                            == 3 && isOpenEnded(board, i, j, stone)) {
                        board[i][j] = 0;
                        return new Point(i, j);
                    }
                    board[i][j] = 0;
                }
            }
        }
        return null;
    }
    private boolean isOpenEnded(int[][] board, int row, int
            col, int stone) {
        int[][] dirs = {{0,1}, {1,0}, {1,1}, {1,-1}};
        for (int[] dir : dirs) {
            int count = 1;
            int openEnds = 0;
            int r1 = row + dir[0], c1 = col + dir[1];
            while (r1 >= 0 && r1 < board.length && c1 >= 0
                    && c1 < board.length && board[r1][c1] == stone) {
                count++;
                r1 += dir[0];
                c1 += dir[1];
            }
            if (r1 >= 0 && r1 < board.length && c1 >= 0 &&
                    c1 < board.length && board[r1][c1] == 0) openEnds++;
            int r2 = row - dir[0], c2 = col - dir[1];
            while (r2 >= 0 && r2 < board.length && c2 >= 0
                    && c2 < board.length && board[r2][c2] == stone) {
                count++;
                r2 -= dir[0];
                c2 -= dir[1];
            }
            if (r2 >= 0 && r2 < board.length && c2 >= 0 &&
                    c2 < board.length && board[r2][c2] == 0) openEnds++;
            if (count == 3 && openEnds == 2) return true;
        }
        return false;
    }
    private Point findBestMoveByEvaluation(int[][] board,
            int myStone, int opponentStone) {
        Point bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        List<Point> candidates = getCandidateMoves(board);
        for (Point move : candidates) {
            board[move.x][move.y] = myStone;
            int myScore = evaluatePosition(board, move.x,
                    move.y, myStone);
            board[move.x][move.y] = opponentStone;
            int oppScore = evaluatePosition(board, move.x,
                    move.y, opponentStone);
            board[move.x][move.y] = 0;
            int score = myScore + oppScore / 2;
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove != null ? bestMove :
        candidates.get(0);
    }
    private List<Point> getCandidateMoves(int[][] board) {
        List<Point> candidates = new ArrayList<>();
        boolean[][] visited = new boolean[board.length]
                [board.length];
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] != 0) {
                    for (int di = -2; di <= 2; di++) {
                        for (int dj = -2; dj <= 2; dj++) {
                            int ni = i + di, nj = j + dj;
                            if (ni >= 0 && ni < board.length
                                    && nj >= 0 && nj < board.length &&
                                    board[ni][nj] == 0 && !
                                    visited[ni][nj]) {
                                candidates.add(new Point(ni,
                                        nj));
                                visited[ni][nj] = true;
                            }
                        }
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            candidates.add(new Point(board.length / 2,
                    board.length / 2));
        }
        return candidates;
    }
    private int evaluatePosition(int[][] board, int row, int
            col, int stone) {
        int score = 0;
        int maxCount = countMaxInLine(board, row, col,
                stone);
        if (maxCount >= 5) score += 100000;
        else if (maxCount == 4) score += 10000;
        else if (maxCount == 3) score += 1000;
        else if (maxCount == 2) score += 100;
        else score += 10;
        return score;
    }
    private int countMaxInLine(int[][] board, int row, int
            col, int stone) {
        int[][] dirs = {{0,1}, {1,0}, {1,1}, {1,-1}};
        int maxCount = 0;
        for (int[] dir : dirs) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int r = row + dir[0] * i, c = col + dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            for (int i = 1; i < 5; i++) {
                int r = row - dir[0] * i, c = col - dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            maxCount = Math.max(maxCount, count);
        }
        return maxCount;
    }
}
// 상 난이도: 미니맥스 + 알파베타 가지치기 + 심화 평가
class HardAI implements OmokAI {
    private static final int MAX_DEPTH = 3;
    private int searchCount = 0;
    @Override
    public Point getNextMove(int[][] board, boolean
            isBlackTurn) {
        int myStone = isBlackTurn ? 2 : 1;
        int opponentStone = isBlackTurn ? 1 : 2;
        searchCount = 0;
        // 1. 즉시 승리
        Point winMove = findCriticalMove(board, myStone, 5);
        if (winMove != null) return winMove;
        // 2. 상대 승리 막기
        Point blockWin = findCriticalMove(board,
                opponentStone, 5);
        if (blockWin != null) return blockWin;
        // 3. 4목 만들기
        Point fourMove = findCriticalMove(board, myStone,
                4);
        if (fourMove != null) return fourMove;
        // 4. 상대 4목 막기
        Point blockFour = findCriticalMove(board,
                opponentStone, 4);
        if (blockFour != null) return blockFour;
        // 5. 쌍삼(double three) 만들기
        Point doubleThree = findDoubleThree(board, myStone);
        if (doubleThree != null) return doubleThree;
        // 6. 미니맥스 탐색
        return minimaxSearch(board, myStone, opponentStone);
    }
    private Point findCriticalMove(int[][] board, int stone,
            int targetCount) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = stone;
                    if (countMaxInLine(board, i, j, stone)
                            >= targetCount) {
                        board[i][j] = 0;
                        return new Point(i, j);
                    }
                    board[i][j] = 0;
                }
            }
        }
        return null;
    }
    private Point findDoubleThree(int[][] board, int stone)
            {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = stone;
                    int threeCount = countThreeLines(board,
                            i, j, stone);
                    board[i][j] = 0;
                    if (threeCount >= 2) {
                        return new Point(i, j);
                    }
                }
            }
        }
        return null;
    }
    private int countThreeLines(int[][] board, int row, int
            col, int stone) {
        int[][] dirs = {{0,1}, {1,0}, {1,1}, {1,-1}};
        int threeCount = 0;
        for (int[] dir : dirs) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int r = row + dir[0] * i, c = col + dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            for (int i = 1; i < 5; i++) {
                int r = row - dir[0] * i, c = col - dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            if (count == 3) threeCount++;
        }
        return threeCount;
    }
    private Point minimaxSearch(int[][] board, int myStone,
            int opponentStone) {
        Point bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        List<Point> candidates = getSmartCandidates(board);
        for (Point move : candidates) {
            board[move.x][move.y] = myStone;
            int score = minimax(board, MAX_DEPTH - 1, false,
                    myStone, opponentStone,
                    Integer.MIN_VALUE,
                    Integer.MAX_VALUE);
            board[move.x][move.y] = 0;
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove != null ? bestMove :
        candidates.get(0);
    }
    private int minimax(int[][] board, int depth, boolean
            isMaximizing,
            int myStone, int opponentStone, int
            alpha, int beta) {
        searchCount++;
        if (depth == 0 || searchCount > 5000) {
            return evaluateBoardAdvanced(board, myStone,
                    opponentStone);
        }
        List<Point> moves = getSmartCandidates(board);
        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Point move : moves) {
                board[move.x][move.y] = myStone;
                int eval = minimax(board, depth - 1, false,
                        myStone, opponentStone, alpha, beta);
                board[move.x][move.y] = 0;
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Point move : moves) {
                board[move.x][move.y] = opponentStone;
                int eval = minimax(board, depth - 1, true,
                        myStone, opponentStone, alpha, beta);
                board[move.x][move.y] = 0;
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }
    private List<Point> getSmartCandidates(int[][] board) {
        List<Point> candidates = new ArrayList<>();
        boolean[][] visited = new boolean[board.length]
                [board.length];
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] != 0) {
                    for (int di = -2; di <= 2; di++) {
                        for (int dj = -2; dj <= 2; dj++) {
                            int ni = i + di, nj = j + dj;
                            if (ni >= 0 && ni < board.length
                                    && nj >= 0 && nj < board.length &&
                                    board[ni][nj] == 0 && !
                                    visited[ni][nj]) {
                                candidates.add(new Point(ni,
                                        nj));
                                visited[ni][nj] = true;
                            }
                        }
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            candidates.add(new Point(board.length / 2,
                    board.length / 2));
        }
        // 후보 수 제한 (성능 향상)
        if (candidates.size() > 15) {
            candidates = candidates.subList(0, 15);
        }
        return candidates;
    }
    private int evaluateBoardAdvanced(int[][] board, int
            myStone, int opponentStone) {
        int score = 0;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == myStone) {
                    score += evaluatePositionAdvanced(board,
                            i, j, myStone);
                } else if (board[i][j] == opponentStone) {
                    score -= evaluatePositionAdvanced(board,
                            i, j, opponentStone) * 1.1;
                }
            }
        }
        return score;
    }
    private int evaluatePositionAdvanced(int[][] board, int
            row, int col, int stone) {
        int score = 0;
        int maxCount = countMaxInLine(board, row, col,
                stone);
        if (maxCount >= 5) score += 1000000;
        else if (maxCount == 4) score += 50000;
        else if (maxCount == 3) score += 5000;
        else if (maxCount == 2) score += 500;
        else score += 50;
        // 중앙 가중치
        int center = board.length / 2;
        int distFromCenter = Math.abs(row - center) +
                Math.abs(col - center);
        score += (15 - distFromCenter) * 10;
        return score;
    }
    private int countMaxInLine(int[][] board, int row, int
            col, int stone) {
        int[][] dirs = {{0,1}, {1,0}, {1,1}, {1,-1}};
        int maxCount = 0;
        for (int[] dir : dirs) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int r = row + dir[0] * i, c = col + dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            for (int i = 1; i < 5; i++) {
                int r = row - dir[0] * i, c = col - dir[1] *
                        i;
                if (r >= 0 && r < board.length && c >= 0 &&
                        c < board.length && board[r][c] == stone) count++;
                else break;
            }
            maxCount = Math.max(maxCount, count);
        }
        return maxCount;
    }
}
// ============================================================
// GamePanel
// ============================================================
class GamePanel extends JPanel {
    private MainFrame mainFrame;
    private BoardPanel boardPanel;
    private StatusPanel statusPanel;
    private ControlPanel controlPanel;
    private MoveHistoryPanel moveHistoryPanel;
    private GameController gameController;
    public GamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        gameController = new GameController();
        boardPanel = new BoardPanel(gameController);
        statusPanel = new StatusPanel(gameController);
        controlPanel = new ControlPanel(gameController,
                mainFrame);
        moveHistoryPanel = new
                MoveHistoryPanel(gameController);
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(controlPanel, BorderLayout.NORTH);
        rightPanel.add(moveHistoryPanel,
                BorderLayout.CENTER);
        add(boardPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.NORTH);
        add(rightPanel, BorderLayout.EAST);
        gameController.setBoardPanel(boardPanel);
        gameController.setStatusPanel(statusPanel);
        gameController.setMoveHistoryPanel(moveHistoryPanel);
    }
}
// ============================================================
// GameController
// ============================================================
class GameController {
    private static final int BOARD_SIZE = 15;
    private int[][] board;
    private boolean isBlackTurn;
    private boolean gameOver;
    private boolean isPaused;
    private List<Point> moveHistory;
    private Stack<Point> undoStack;
    private Stack<Point> redoStack;
    private BoardPanel boardPanel;
    private StatusPanel statusPanel;
    private MoveHistoryPanel moveHistoryPanel;
    private Point winStart, winEnd;
    private long gameStartTime;
    private TimerThread timerThread;
    private int remainingTime;
    private int comboCount;
    private Point lastMove;
    private OmokAI aiPlayer;
    public GameController() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        moveHistory = new ArrayList<>();
        undoStack = new Stack<>();
        redoStack = new Stack<>();
        isBlackTurn = true;
        gameOver = false;
        isPaused = false;
        gameStartTime = System.currentTimeMillis();
        comboCount = 0;
        if (GameSettings.isAIMode) {
            switch (GameSettings.aiDifficulty) {
                case 0: aiPlayer = new EasyAI(); break;
                case 1: aiPlayer = new NormalAI(); break;
                case 2: aiPlayer = new HardAI(); break;
            }
        }
        startTurnTimer();
    }
    public void setBoardPanel(BoardPanel panel)
            { this.boardPanel = panel; }
    public void setStatusPanel(StatusPanel panel)
            { this.statusPanel = panel; }
    public void setMoveHistoryPanel(MoveHistoryPanel panel)
            { this.moveHistoryPanel = panel; }
    private void startTurnTimer() {
        remainingTime = GameSettings.timeLimit;
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
        }
        timerThread = new TimerThread();
        timerThread.start();
    }
    class TimerThread extends Thread {
        @Override
        public void run() {
            try {
                while (remainingTime > 0 && !gameOver) {
                    Thread.sleep(1000);
                    if (!isPaused && !gameOver) {
                        remainingTime--;
                        SwingUtilities.invokeLater(() -> {
                            if (statusPanel != null) {
                                statusPanel.updateStatus();
                            }
                        });
                        if (remainingTime <= 0) {
                            SwingUtilities.invokeLater(() ->
                            handleTimeOut());
                        }
                    }
                }
            } catch (InterruptedException e) {
            }
        }
    }
    private void handleTimeOut() {
        JOptionPane.showMessageDialog(boardPanel,
                (isBlackTurn ? GameSettings.player1Name :
        GameSettings.player2Name) +
                "님의 시간이 초과되었습니다!",
                "시간 초과", JOptionPane.WARNING_MESSAGE);
        isBlackTurn = !isBlackTurn;
        startTurnTimer();
    }
    public boolean placeStone(int row, int col) {
        if (gameOver || isPaused || board[row][col] != 0)
                return false;
        board[row][col] = isBlackTurn ? 1 : 2;
        Point move = new Point(row, col);
        moveHistory.add(move);
        undoStack.push(move);
        redoStack.clear();
        if (lastMove != null && checkCombo(row, col)) {
            comboCount++;
            boardPanel.showComboEffect(comboCount);
        } else {
            comboCount = 0;
        }
        lastMove = move;
        boolean won = checkWin(row, col);
        if (statusPanel != null) statusPanel.updateStatus();
        if (moveHistoryPanel != null)
                moveHistoryPanel.updateHistory();
        boardPanel.repaint();
        if (won) {
            gameOver = true;
            if (timerThread != null)
                    timerThread.interrupt();
            long gameTime = System.currentTimeMillis() -
                    gameStartTime;
            GameStats.recordWin(isBlackTurn, gameTime,
                    GameSettings.player1Name,
                    GameSettings.player2Name);
            ReplayManager.saveReplay(moveHistory,
                    GameSettings.player1Name,
                    GameSettings.player2Name, isBlackTurn);
            Timer fireworkTimer = new Timer(50, null);
            fireworkTimer.addActionListener(new
                    ActionListener() {
                int count = 0;
                public void actionPerformed(ActionEvent e) {
                    boardPanel.addFirework();
                    count++;
                    if (count >= 40) {
                        fireworkTimer.stop();
                        showWinMessage();
                    }
                }
            });
            fireworkTimer.start();
            return true;
        }
        if (moveHistory.size() == BOARD_SIZE * BOARD_SIZE) {
            gameOver = true;
            if (timerThread != null)
                    timerThread.interrupt();
            JOptionPane.showMessageDialog(boardPanel,
                    "무승부입니다!", "게임 종료",
                    JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        isBlackTurn = !isBlackTurn;
        startTurnTimer();
        if (GameSettings.isAIMode && !isBlackTurn && !
                gameOver) {
            Timer aiTimer = new Timer(800, e -> {
                Point aiMove = aiPlayer.getNextMove(board,
                        isBlackTurn);
                if (aiMove != null) {
                    placeStone(aiMove.x, aiMove.y);
                }
            });
            aiTimer.setRepeats(false);
            aiTimer.start();
        }
        return true;
    }
    private boolean checkCombo(int row, int col) {
        int stone = board[row][col];
        int count3 = 0, count4 = 0;
        int[][] directions = {{0,1}, {1,0}, {1,1}, {1,-1}};
        for (int[] dir : directions) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int newRow = row + dir[0] * i;
                int newCol = col + dir[1] * i;
                if (isValid(newRow, newCol) && board[newRow]
                        [newCol] == stone) {
                    count++;
                } else break;
            }
            for (int i = 1; i < 5; i++) {
                int newRow = row - dir[0] * i;
                int newCol = col - dir[1] * i;
                if (isValid(newRow, newCol) && board[newRow]
                        [newCol] == stone) {
                    count++;
                } else break;
            }
            if (count == 3) count3++;
            if (count == 4) count4++;
        }
        return count3 >= 1 || count4 >= 1;
    }
    private boolean checkWin(int row, int col) {
        int stone = board[row][col];
        int[][] directions = {{0,1}, {1,0}, {1,1}, {1,-1}};
        for (int[] dir : directions) {
            int count = 1;
            int startRow = row, startCol = col;
            int endRow = row, endCol = col;
            for (int i = 1; i < 5; i++) {
                int newRow = row + dir[0] * i;
                int newCol = col + dir[1] * i;
                if (isValid(newRow, newCol) && board[newRow]
                        [newCol] == stone) {
                    count++;
                    endRow = newRow;
                    endCol = newCol;
                } else break;
            }
            for (int i = 1; i < 5; i++) {
                int newRow = row - dir[0] * i;
                int newCol = col - dir[1] * i;
                if (isValid(newRow, newCol) && board[newRow]
                        [newCol] == stone) {
                    count++;
                    startRow = newRow;
                    startCol = newCol;
                } else break;
            }
            if (count >= 5) {
                winStart = new Point(startRow, startCol);
                winEnd = new Point(endRow, endCol);
                return true;
            }
        }
        return false;
    }
    private boolean isValid(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 &&
                col < BOARD_SIZE;
    }
    private void showWinMessage() {
        String winner = isBlackTurn ?
                GameSettings.player1Name : GameSettings.player2Name;
        JOptionPane.showMessageDialog(boardPanel,
                winner + "님이 승리하였습니다!\n게임 시간: " +
                (System.currentTimeMillis() - gameStartTime) /
                1000 + "초\n착수 횟수: " +
                moveHistory.size() + "수",
                "게임 종료", JOptionPane.INFORMATION_MESSAGE);
    }
    public void newGame() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        moveHistory.clear();
        undoStack.clear();
        redoStack.clear();
        isBlackTurn = true;
        gameOver = false;
        isPaused = false;
        winStart = null;
        winEnd = null;
        comboCount = 0;
        lastMove = null;
        gameStartTime = System.currentTimeMillis();
        startTurnTimer();
        if (statusPanel != null) statusPanel.updateStatus();
        if (moveHistoryPanel != null)
                moveHistoryPanel.updateHistory();
        boardPanel.clearFireworks();
        boardPanel.clearComboEffects();
        boardPanel.repaint();
    }
    public void undo() {
        if (!undoStack.isEmpty() && !gameOver) {
            Point lastMove = undoStack.pop();
            board[lastMove.x][lastMove.y] = 0;
            moveHistory.remove(moveHistory.size() - 1);
            redoStack.push(lastMove);
            isBlackTurn = !isBlackTurn;
            startTurnTimer();
            if (statusPanel != null)
                    statusPanel.updateStatus();
            if (moveHistoryPanel != null)
                    moveHistoryPanel.updateHistory();
            boardPanel.repaint();
        }
    }
    public void redo() {
        if (!redoStack.isEmpty() && !gameOver) {
            Point move = redoStack.pop();
            board[move.x][move.y] = isBlackTurn ? 1 : 2;
            moveHistory.add(move);
            undoStack.push(move);
            isBlackTurn = !isBlackTurn;
            startTurnTimer();
            if (statusPanel != null)
                    statusPanel.updateStatus();
            if (moveHistoryPanel != null)
                    moveHistoryPanel.updateHistory();
            boardPanel.repaint();
        }
    }
    public void pauseGame() {
        isPaused = !isPaused;
        if (statusPanel != null) statusPanel.updateStatus();
    }
    public void saveGame(String filename) {
        try {
            PrintWriter writer = new PrintWriter(new
                    FileWriter(filename));
            writer.println(isBlackTurn ? 1 : 0);
            for (Point move : moveHistory) {
                writer.println(move.x + "," + move.y);
            }
            writer.close();
            JOptionPane.showMessageDialog(boardPanel,
                    "게임이 저장되었습니다!", "저장 완료",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(boardPanel,
                    "저장 실패: " + e.getMessage(), "오류",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    public void loadGame(String filename) {
        try {
            BufferedReader reader = new BufferedReader(new
                    FileReader(filename));
            newGame();
            String firstLine = reader.readLine();
            isBlackTurn = firstLine.equals("1");
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int row = Integer.parseInt(parts[0]);
                int col = Integer.parseInt(parts[1]);
                placeStone(row, col);
            }
            reader.close();
            JOptionPane.showMessageDialog(boardPanel,
                    "게임이 불러와졌습니다!", "불러오기 완료",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(boardPanel,
                    "불러오기 실패: " + e.getMessage(), "오류",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    public int[][] getBoard() { return board; }
    public boolean isBlackTurn() { return isBlackTurn; }
    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return isPaused; }
    public Point getWinStart() { return winStart; }
    public Point getWinEnd() { return winEnd; }
    public List<Point> getMoveHistory() { return
                moveHistory; }
    public int getRemainingTime() { return remainingTime; }
    public BoardPanel getBoardPanel() { return boardPanel; }
}
// ============================================================
//BoardPanel - 바둑판 렌더링 패널
// ============================================================
class BoardPanel extends JPanel {
    private static final int CELL_SIZE = 35;
    private static final int BOARD_SIZE = 15;
    private static final int MARGIN = 40;
    private GameController controller;
    private Point hoverPoint;
    private List<Firework> fireworks;
    private Timer animationTimer;
    private List<ComboEffect> comboEffects;
    public BoardPanel(GameController controller) {
        this.controller = controller;
        this.fireworks = new ArrayList<>();
        this.comboEffects = new ArrayList<>();
        setPreferredSize(new Dimension(
                BOARD_SIZE * CELL_SIZE + MARGIN * 2,
                BOARD_SIZE * CELL_SIZE + MARGIN * 2
                ));
        applyTheme();
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                ClickSound stoneSound = new ClickSound("sounds/StoneSound.wav");
                stoneSound.playOnce();
                handleMouseClick(e.getX(), e.getY());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int col = (e.getX() - MARGIN + CELL_SIZE / 2) /
                        CELL_SIZE;
                int row = (e.getY() - MARGIN + CELL_SIZE / 2) /
                        CELL_SIZE;
                if (row >= 0 && row < BOARD_SIZE && col >= 0 &&
                        col < BOARD_SIZE) {
                    if (hoverPoint == null || hoverPoint.x !=
                            row || hoverPoint.y != col) {
                        hoverPoint = new Point(row, col);
                        repaint();
                    }
                } else {
                    if (hoverPoint != null) {
                        hoverPoint = null;
                        repaint();
                    }
                }
            }
        });
        animationTimer = new Timer(30, e -> {
            updateFireworks();
            updateComboEffects();
            repaint();
        });
        animationTimer.start();
    }
    private void applyTheme() {
        switch (GameSettings.theme) {
            case "클래식":
            setBackground(new Color(220, 179, 92));
            break;
            case "모던":
            setBackground(new Color(200, 200, 220));
            break;
            case "다크":
            setBackground(new Color(40, 40, 40));
            break;
        }
    }
    private void handleMouseClick(int x, int y) {
        if (controller.isPaused()) return;
        if (GameSettings.isAIMode && !controller.isBlackTurn())
                return;
        int col = (x - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
        int row = (y - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col <
                BOARD_SIZE) {
            controller.placeStone(row, col);
        }
    }
    public void addFirework() {
        Random rand = new Random();
        int x = rand.nextInt(getWidth());
        int y = rand.nextInt(getHeight());
        Color color = new Color(rand.nextInt(256),
                rand.nextInt(256), rand.nextInt(256));
        fireworks.add(new Firework(x, y, color));
    }
    private void updateFireworks() {
        for (int i = fireworks.size() - 1; i >= 0; i--) {
            Firework fw = fireworks.get(i);
            fw.update();
            if (fw.isDead()) {
                fireworks.remove(i);
            }
        }
    }
    public void clearFireworks() {
        fireworks.clear();
    }
    public void showComboEffect(int comboCount) {
        comboEffects.add(new ComboEffect(getWidth() / 2,
                getHeight() / 2, comboCount));
    }
    private void updateComboEffects() {
        for (int i = comboEffects.size() - 1; i >= 0; i--) {
            ComboEffect effect = comboEffects.get(i);
            effect.update();
            if (effect.isDead()) {
                comboEffects.remove(i);
            }
        }
    }
    public void clearComboEffects() {
        comboEffects.clear();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        drawGrid(g2d);
        drawCoordinates(g2d);
        drawStones(g2d);
        drawHover(g2d);
        drawWinLine(g2d);
        drawFireworks(g2d);
        drawComboEffects(g2d);
        if (controller.isPaused()) {
            drawPauseOverlay(g2d);
        }
    }
    private void drawGrid(Graphics2D g) {
        Color gridColor = GameSettings.theme.equals("다크") ?
                Color.LIGHT_GRAY : Color.BLACK;
        g.setColor(gridColor);
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < BOARD_SIZE; i++) {
            g.drawLine(MARGIN, MARGIN + i * CELL_SIZE,
                    MARGIN + (BOARD_SIZE - 1) * CELL_SIZE,
                    MARGIN + i * CELL_SIZE);
            g.drawLine(MARGIN + i * CELL_SIZE, MARGIN,
                    MARGIN + i * CELL_SIZE, MARGIN +
                    (BOARD_SIZE - 1) * CELL_SIZE);
        }
        int[] starPoints = {3, 7, 11};
        for (int row : starPoints) {
            for (int col : starPoints) {
                g.fillOval(MARGIN + col * CELL_SIZE - 3, MARGIN
                        + row * CELL_SIZE - 3, 6, 6);
            }
        }
    }
    private void drawCoordinates(Graphics2D g) {
        Color coordColor = GameSettings.theme.equals("다크") ?
                Color.LIGHT_GRAY : Color.BLACK;
        g.setColor(coordColor);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        for (int i = 0; i < BOARD_SIZE; i++) {
            String num = String.valueOf(i + 1);
            g.drawString(num, MARGIN - 20, MARGIN + i *
                    CELL_SIZE + 5);
            g.drawString(num, MARGIN + i * CELL_SIZE - 5,
                    MARGIN - 10);
        }
    }
    private void drawStones(Graphics2D g) {
        int[][] board = controller.getBoard();
        List<Point> history = controller.getMoveHistory();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (board[row][col] != 0) {
                    int x = MARGIN + col * CELL_SIZE;
                    int y = MARGIN + row * CELL_SIZE;
                    if (board[row][col] == 1) { // 흑돌
                        GradientPaint gp = new GradientPaint(
                                x - 15, y - 15, new Color(50, 50, 50),
                                x, y, Color.BLACK
                                );
                        g.setPaint(gp);
                        g.fillOval(x - 15, y - 15, 30, 30);
                        g.setColor(new Color(80, 80, 80));
                        g.fillOval(x - 12, y - 12, 8, 8);
                    } else { // 백돌
                        GradientPaint gp = new GradientPaint(
                                x - 15, y - 15, Color.WHITE,
                                x, y, new Color(230, 230, 230)
                                );
                        g.setPaint(gp);
                        g.fillOval(x - 15, y - 15, 30, 30);
                        g.setColor(Color.LIGHT_GRAY);
                        g.fillOval(x - 12, y - 12, 8, 8);
                        g.setColor(Color.BLACK);
                        g.drawOval(x - 15, y - 15, 30, 30);
                    }
                    if (!history.isEmpty() &&
                            history.get(history.size() - 1).equals(new Point(row, col)))
                            {
                        g.setColor(Color.RED);
                        g.setStroke(new BasicStroke(2));
                        g.drawOval(x - 12, y - 12, 24, 24);
                    }
                }
            }
        }
    }
    private void drawHover(Graphics2D g) {
        if (hoverPoint != null && !controller.isGameOver() && !
                controller.isPaused()) {
            if (GameSettings.isAIMode && !
                    controller.isBlackTurn()) return;
            int[][] board = controller.getBoard();
            if (board[hoverPoint.x][hoverPoint.y] == 0) {
                int x = MARGIN + hoverPoint.y * CELL_SIZE;
                int y = MARGIN + hoverPoint.x * CELL_SIZE;
                g.setColor(new Color(
                        controller.isBlackTurn() ? 0 : 255,
                        controller.isBlackTurn() ? 0 : 255,
                        controller.isBlackTurn() ? 0 : 255,
                        100
                        ));
                g.fillOval(x - 15, y - 15, 30, 30);
            }
        }
    }
    private void drawWinLine(Graphics2D g) {
        Point start = controller.getWinStart();
        Point end = controller.getWinEnd();
        if (start != null && end != null) {
            g.setColor(new Color(255, 0, 0, 180));
            g.setStroke(new BasicStroke(5));
            int x1 = MARGIN + start.y * CELL_SIZE;
            int y1 = MARGIN + start.x * CELL_SIZE;
            int x2 = MARGIN + end.y * CELL_SIZE;
            int y2 = MARGIN + end.x * CELL_SIZE;
            g.drawLine(x1, y1, x2, y2);
        }
    }
    private void drawFireworks(Graphics2D g) {
        for (Firework fw : fireworks) {
            fw.draw(g);
        }
    }
    private void drawComboEffects(Graphics2D g) {
        for (ComboEffect effect : comboEffects) {
            effect.draw(g);
        }
    }
    private void drawPauseOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.setFont(new Font("맑은 고딕", Font.BOLD, 48));
        String text = "일시정지";
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g.drawString(text, x, y);
    }
}
// ============================================================
//Firework - 폭죽 클래스
// ============================================================
class Firework {
    private List<Particle> particles;
    public Firework(int x, int y, Color color) {
        particles = new ArrayList<>();
        Random rand = new Random();
        for (int i = 0; i < 50; i++) {
            double angle = rand.nextDouble() * Math.PI * 2;
            double speed = rand.nextDouble() * 5 + 2;
            particles.add(new Particle(
                    x, y,
                    Math.cos(angle) * speed,
                    Math.sin(angle) * speed,
                    color
                    ));
        }
    }
    public void update() {
        for (Particle p : particles) {
            p.update();
        }
    }
    public boolean isDead() {
        return particles.isEmpty() || particles.get(0).life <=
                0;
    }
    public void draw(Graphics2D g) {
        for (Particle p : particles) {
            p.draw(g);
        }
    }
}
// ============================================================
//Particle - 폭죽 파티클 클래스
// ============================================================
class Particle {
    double x, y;
    double vx, vy;
    Color color;
    int life = 50;
    public Particle(double x, double y, double vx, double vy,
            Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
    }
    public void update() {
        x += vx;
        y += vy;
        vy += 0.2; // 중력 효과
        life--;
    }
    public void draw(Graphics2D g) {
        if (life > 0) {
            g.setColor(new Color(
                    color.getRed(),
                    color.getGreen(),
                    color.getBlue(),
                    Math.min(255, life * 5)
                    ));
            g.fillOval((int)x, (int)y, 6, 6);
        }
    }
}
// ============================================================
//ComboEffect - 콤보 이펙트 클래스
// ============================================================
class ComboEffect {
    private int x, y;
    private int comboCount;
    private int life = 60;
    private int alpha = 255;
    public ComboEffect(int x, int y, int comboCount) {
        this.x = x;
        this.y = y;
        this.comboCount = comboCount;
    }
    public void update() {
        life--;
        y -= 2; // 위로 올라가는 효과
        alpha = Math.max(0, alpha - 4);
    }
    public boolean isDead() {
        return life <= 0;
    }
    public void draw(Graphics2D g) {
        g.setColor(new Color(255, 215, 0, alpha));
        g.setFont(new Font("맑은 고딕", Font.BOLD, 36));
        String text = comboCount + " COMBO!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x - fm.stringWidth(text) / 2, y);
    }
}
// ============================================================
//StatusPanel - 상태 표시 패널
// ============================================================
class StatusPanel extends JPanel {
    private GameController controller;
    private JLabel turnLabel;
    private JLabel moveCountLabel;
    private JLabel timerLabel;
    public StatusPanel(GameController controller) {
        this.controller = controller;
        setBackground(new Color(50, 50, 50));
        setPreferredSize(new Dimension(0, 70));
        setLayout(new FlowLayout(FlowLayout.CENTER, 30, 20));
        turnLabel = new JLabel();
        turnLabel.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        turnLabel.setForeground(Color.WHITE);
        moveCountLabel = new JLabel();
        moveCountLabel.setFont(new Font("맑은 고딕", Font.PLAIN,
                18));
        moveCountLabel.setForeground(Color.LIGHT_GRAY);
        timerLabel = new JLabel();
        timerLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        timerLabel.setForeground(Color.YELLOW);
        add(turnLabel);
        add(moveCountLabel);
        add(timerLabel);
        updateStatus();
    }
    public void updateStatus() {
        if (controller.isPaused()) {
            turnLabel.setText("일시정지");
            turnLabel.setForeground(Color.ORANGE);
        } else if (controller.isGameOver()) {
            String winner = controller.isBlackTurn() ?
                    GameSettings.player1Name :
            GameSettings.player2Name;
            turnLabel.setText(winner + "님 승리!");
            turnLabel.setForeground(new Color(255, 215, 0));
        } else {
            String currentPlayer = controller.isBlackTurn() ?
                    GameSettings.player1Name :
            GameSettings.player2Name;
            String stone = controller.isBlackTurn() ? "흑돌" :
            "백돌";
            turnLabel.setText(stone + " - " + currentPlayer);
            turnLabel.setForeground(Color.WHITE);
        }
        moveCountLabel.setText("착수: " +
                controller.getMoveHistory().size() + "수");
        int remaining = controller.getRemainingTime();
        timerLabel.setText("[시간] " + remaining + "초");
        if (remaining <= 5) {
            timerLabel.setForeground(Color.RED);
        } else {
            timerLabel.setForeground(Color.YELLOW);
        }
    }
}
// ============================================================
//ControlPanel - 컨트롤 패널
// ============================================================
class ControlPanel extends JPanel {
    private GameController controller;
    private MainFrame mainFrame;
    public ControlPanel(GameController controller, MainFrame
            mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        setPreferredSize(new Dimension(200, 400));
        setBackground(new Color(70, 70, 70));
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton newGameBtn = createButton("새 게임");
        JButton pauseBtn = createButton("일시정지");
        JButton undoBtn = createButton("무르기");
        JButton redoBtn = createButton("다시하기");
        JButton saveBtn = createButton("저장");
        JButton loadBtn = createButton("불러오기");
        JButton rankingBtn = createButton("랭킹");
        JButton menuBtn = createButton("메뉴");
        newGameBtn.addActionListener(e ->
        controller.newGame());
        pauseBtn.addActionListener(e -> {
            controller.pauseGame();
            controller.getBoardPanel().repaint();
        });
        undoBtn.addActionListener(e -> controller.undo());
        redoBtn.addActionListener(e -> controller.redo());
        saveBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("게임 저장");
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                controller.saveGame(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });
        loadBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("게임 불러오기");
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                controller.loadGame(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });
        rankingBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== 오목 랭킹 ===\n\n");
            for (PlayerStats player :
            GameStats.getPlayerRankings()) {
                sb.append(String.format("이름: %s\n",
                        player.name));
                sb.append(String.format(" 승리 횟수: %d회 (흑: %d,백: %d)\n",
                        player.totalWins, player.blackWins,
                        player.whiteWins));
                sb.append(String.format(" 최대 연승: %d연승\n\n",
                        player.maxStreak));
            }
            if (GameStats.getPlayerRankings().isEmpty()) {
                sb.append("아직 기록이 없습니다.");
            }
            JOptionPane.showMessageDialog(this, sb.toString(),
                    "오목 랭킹", JOptionPane.INFORMATION_MESSAGE);
        });
        menuBtn.addActionListener(e ->
        mainFrame.showStartScreen());
        add(newGameBtn, gbc);
        add(pauseBtn, gbc);
        add(undoBtn, gbc);
        add(redoBtn, gbc);
        add(saveBtn, gbc);
        add(loadBtn, gbc);
        add(rankingBtn, gbc);
        add(menuBtn, gbc);
    }
    private JButton createButton(String text) {
        ClickSound clickSound = new ClickSound("sounds/ButtonClick.wav");
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(160, 40));
        button.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        button.setBackground(new Color(90, 90, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clickSound.addTo(button);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(255, 140, 0));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(90, 90, 90));
            }
        });
        return button;
    }
}
// ============================================================
//MoveHistoryPanel - 착수 이력 패널
// ============================================================
class MoveHistoryPanel extends JPanel {
    private GameController controller;
    private JTextArea historyArea;
    public MoveHistoryPanel(GameController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(new Color(70, 70, 70));
        setPreferredSize(new Dimension(200, 0));
        JLabel titleLabel = new JLabel("착수 이력");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0,
                10, 0));
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("맑은 고딕", Font.PLAIN,
                12));
        historyArea.setBackground(new Color(50, 50, 50));
        historyArea.setForeground(Color.WHITE);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new
                Color(90, 90, 90)));
        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        updateHistory();
    }
    public void updateHistory() {
        StringBuilder sb = new StringBuilder();
        List<Point> history = controller.getMoveHistory();
        for (int i = 0; i < history.size(); i++) {
            Point move = history.get(i);
            String playerName = (i % 2 == 0) ?
                    GameSettings.player1Name : GameSettings.player2Name;
            String stone = (i % 2 == 0) ? "[흑]" : "[백]";
            sb.append(String.format("%d. %s %s (%d, %d)\n",
                    i + 1, stone, playerName, move.x + 1, move.y +
                    1));
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }
}
