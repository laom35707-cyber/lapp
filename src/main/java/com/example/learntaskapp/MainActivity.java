package com.example.learntaskapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {
    // 界面组件
    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private TaskDatabaseHelper dbHelper;

    // 按钮和文本
    private Button btnTimer, btnRest, btnMotivation;
    private TextView timerText;
    
    // 计时器相关
    private Handler timerHandler = new Handler();
    private long startTime = 0;
    private long elapsedTime = 0;
    private boolean isRunning = false;

    // 激励图片资源ID（你需要把图片放到res/drawable文件夹）
    private int[] motivationImages = {
            R.drawable.rog_phone,      // Rog枪神9Plus超竞版
            R.drawable.s24_ultra       // 三星S24 Ultra
    };
    private int currentImageIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化数据库
        dbHelper = new TaskDatabaseHelper(this);

        // 初始化任务列表（仅第一次运行）
        if (dbHelper.getAllTasks().isEmpty()) {
            initializeTasks();
        }

        // 从数据库获取任务
        taskList = dbHelper.getAllTasks();

        // 设置 RecyclerView（任务列表）
        setupRecyclerView();

        // 初始化界面组件
        setupUIComponents();

        // 设置按钮点击事件
        setupButtonListeners();
    }

    // 设置任务列表
    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);
    }

    // 初始化界面组件
    private void setupUIComponents() {
        btnTimer = findViewById(R.id.btn_timer);
        btnRest = findViewById(R.id.btn_rest);
        btnMotivation = findViewById(R.id.btn_motivation);
        timerText = findViewById(R.id.timer_text);
        
        // 初始显示时间
        timerText.setText("00:00:00");
    }

    // 设置按钮点击事件
    private void setupButtonListeners() {
        // 计时器按钮
        btnTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRunning) {
                    // 开始计时
                    startTime = System.currentTimeMillis() - elapsedTime;
                    timerHandler.postDelayed(timerRunnable, 0);
                    isRunning = true;
                    btnTimer.setText("暂停计时");
                } else {
                    // 暂停计时
                    timerHandler.removeCallbacks(timerRunnable);
                    isRunning = false;
                    btnTimer.setText("继续计时");
                }
            }
        });

        // 休息提醒按钮
        btnRest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRestReminder();
            }
        });

        // 激励图片按钮
        btnMotivation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMotivationImages();
            }
        });
    }

    // 初始化任务列表（你的学习任务）
    private void initializeTasks() {
        List<Task> initialTasks = new ArrayList<>();
        
        // 必须任务
        initialTasks.add(new Task("语文:完成家作（可以抄，古诗要背）", "必须"));
        initialTasks.add(new Task("数学:听李红艳的课，讲给球球听，做家作", "必须"));
        initialTasks.add(new Task("英语:听词汇课，做家作（词组必须背）", "必须"));
        initialTasks.add(new Task("物理:回忆王莹的课，讲给球球听，做家作", "必须"));
        initialTasks.add(new Task("化学:回忆牟利荣的课，讲给球球听，做家作", "必须"));
        
        // 可选任务
        initialTasks.add(new Task("语文:复习古诗课文，写作文，做阅读", "可选"));
        initialTasks.add(new Task("数学:看课打基础，做练习", "可选"));
        initialTasks.add(new Task("英语:看课打基础，慢慢来", "可选"));
        initialTasks.add(new Task("物理:听课外课，做一课一练", "可选"));
        initialTasks.add(new Task("化学:听课外课，做一课一练", "可选"));

        // 保存到数据库
        for (Task task : initialTasks) {
            dbHelper.addTask(task);
        }
    }

    // 任务点击事件（打卡/取消打卡）
    @Override
    public void onTaskClick(int position) {
        Task task = taskList.get(position);
        
        // 切换完成状态
        task.setCompleted(!task.isCompleted());
        
        // 记录完成时间
        if (task.isCompleted()) {
            task.setCompletedTime(System.currentTimeMillis());
        } else {
            task.setCompletedTime(0);
        }
        
        // 更新数据库
        dbHelper.updateTask(task);
        
        // 刷新显示
        adapter.notifyItemChanged(position);
        
        // 显示完成时间（如果完成了）
        if (task.isCompleted()) {
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault())
                    .format(new Date(task.getCompletedTime()));
            showCompletionMessage(task.getName() + " 完成于 " + time);
        }
    }

    // 显示完成消息
    private void showCompletionMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle("任务完成！")
                .setMessage(message)
                .setPositiveButton("继续努力", null)
                .show();
    }

    // 显示休息提醒
    private void showRestReminder() {
        new AlertDialog.Builder(this)
                .setTitle("休息提醒 ⏰")
                .setMessage("学习45分钟后，记得休息10分钟哦！\n\n站起来走走，喝点水，保护眼睛～")
                .setPositiveButton("好的，休息一下", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 暂停计时器
                        if (isRunning) {
                            timerHandler.removeCallbacks(timerRunnable);
                            isRunning = false;
                            btnTimer.setText("继续计时");
                        }
                    }
                })
                .setNegativeButton("继续学习", null)
                .show();
    }

    // 显示激励图片
    private void showMotivationImages() {
        // 创建自定义布局
        View dialogView = getLayoutInflater().inflate(R.layout.motivation_dialog, null);
        ImageView imageView = dialogView.findViewById(R.id.motivation_image);
        TextView titleView = dialogView.findViewById(R.id.image_title);
        Button nextButton = dialogView.findViewById(R.id.next_button);
        
        // 显示当前图片
        showCurrentImage(imageView, titleView);
        
        // 创建对话框
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("关闭", null)
                .create();
        
        // 下一张按钮点击事件
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentImageIndex = (currentImageIndex + 1) % motivationImages.length;
                showCurrentImage(imageView, titleView);
            }
        });
        
        dialog.show();
    }

    // 显示当前激励图片
    private void showCurrentImage(ImageView imageView, TextView titleView) {
        int imageRes = motivationImages[currentImageIndex];
        String title = "";
        
        // 设置图片和标题
        if (currentImageIndex == 0) {
            title = "Rog枪神9Plus超竞版 🎮";
        } else if (currentImageIndex == 1) {
            title = "三星S24 Ultra 📱";
        }
        
        // 加载图片
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), imageRes);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
        
        titleView.setText(title);
    }

    // 计时器运行代码
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            elapsedTime = System.currentTimeMillis() - startTime;
            int seconds = (int) (elapsedTime / 1000);
            int minutes = seconds / 60;
            int hours = minutes / 60;
            seconds = seconds % 60;
            minutes = minutes % 60;

            // 更新显示时间
            timerText.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
            
            // 每45分钟提醒休息
            if (minutes % 45 == 0 && minutes > 0 && seconds == 0) {
                showRestReminder();
            }
            
            // 继续计时
            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理计时器
        timerHandler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 暂停时停止计时
        if (isRunning) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 恢复时重新开始计时（如果之前在运行）
        if (isRunning) {
            timerHandler.postDelayed(timerRunnable, 0);
        }
    }
}