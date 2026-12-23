package studio.mediaview.music;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.api.component.widget.window.LifecycleCallable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.util.net.URIUtils;
import com.rapid.framework.vfs.VirtualFile;

import java.net.URI;
import java.util.Timer;
import java.util.TimerTask;

import studio.musicplayer.R;

/**
 * 音乐播放器视图
 *
 * @author Scave
 */
public class MusicWindow extends LinearLayoutCompat
        implements Window, LifecycleCallable{
    public final static String CHANNEL_MUSIC = "music";

    private VirtualFile virtualFile;
    private AppCompatTextView startTimeView;
    private AppCompatTextView endTimeView;
    private AppCompatTextView titleView;
    private AppCompatSeekBar seekBar;
    private AppCompatImageView previousBtn;
    private AppCompatImageView playBtn;
    private AppCompatImageView nextBtn;
    private MediaPlayer player = new MediaPlayer();
    private boolean isPause;
    private boolean clicked;

    private int duration;

    Timer timer = new Timer();
    TimerTask mTimerTask = new TimerTask() {
        @Override
        public void run() {
            if (player.isPlaying() && !seekBar.isPressed()) {
                handleProgress.sendEmptyMessage(0);
            }
        }
    };

    Handler handleProgress = new Handler(Looper.getMainLooper()) {
        public void handleMessage(Message msg) {
            int position = player.getCurrentPosition();
            if (duration > 0) {
                seekBar.setProgress(position);
                startTimeView.setText(formatTime(position));
                endTimeView.setText(formatTime(duration));
            }
        }
    };

    public MusicWindow(@NonNull Context context) {
        super(context);
        initView(context);
        player.setAudioStreamType(AudioManager.STREAM_MUSIC);
    }

    private void initView(Context context) {
        LayoutInflater.from(context).inflate(R.layout.widget_window_music, this);
        startTimeView = findViewById(R.id.music_start_time);
        endTimeView = findViewById(R.id.music_end_time);
        titleView = findViewById(R.id.music_title);
        seekBar = findViewById(R.id.music_seekbar);
        previousBtn = findViewById(R.id.music_last);
        playBtn = findViewById(R.id.music_play);
        nextBtn = findViewById(R.id.music_next);

        player.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() {
            @Override
            public void onBufferingUpdate(MediaPlayer mp, int percent) {
                seekBar.setSecondaryProgress((int) ((percent * 1.0 / 100) * seekBar.getMax()));
            }
        });
        player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                if (mp.isPlaying()) {
                    mp.stop();
                    mp.start();
                }else {
                    mp.start();
                }

                seekBar.setMax((duration = mp.getDuration()));
                timer.schedule(mTimerTask, 0, 1000);
                playBtn.setImageResource(R.drawable.ic_window_music_pause);
            }
        });
        player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                startTimeView.setText(endTimeView.getText());
                mp.reset();
                playBtn.setImageResource(R.drawable.ic_window_music_play);
            }
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                //player.seekTo(seekBar.getProgress());
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                player.seekTo(seekBar.getProgress());
            }
        });
        playBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (player.isPlaying()) {
                    clicked = true;
                    player.pause();
                    playBtn.setImageResource(R.drawable.ic_window_music_play);
                } else {
                    clicked = false;
                    player.start();
                    playBtn.setImageResource(R.drawable.ic_window_music_pause);
                }
            }
        });
        previousBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                player.seekTo(player.getCurrentPosition() - 10 * 1000);
            }
        });
        nextBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                player.seekTo(player.getCurrentPosition() + 10 * 1000);
            }
        });
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public String getChannel() {
        return CHANNEL_MUSIC;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return this.virtualFile;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        try {
            URI uri = virtualFile.asURI();
            if (URIUtils.isFile(uri)) {
                player.setDataSource(uri.getPath());
                player.prepareAsync();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        titleView.setText(virtualFile.getName());
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        player.reset();
        openVirtualFile(virtualFile);
    }

    @Override
    public void onClose() {
        timer.cancel();
        timer = null;
        player.stop();
        player.reset();
        player = null;
        virtualFile = null;
    }

    @Override
    public void onPause() {
        isPause = true;
        player.pause();
    }

    @Override
    public void onResume() {
        if (isPause && !clicked) {
            player.start();
        }
    }

    /*@Override
    public MusicWindowState getState() {
        return new MusicWindowState(seekBar.getProgress());
    }

    @Override
    public void loadState(MusicWindowState state) {
        //seekBar.setProgress(state.position);
    }*/

    private static String formatTime(int time) {
        if (time / 1000 % 60 < 10) {
            return time / 1000 / 60 + ":0" + time / 1000 % 60;
        } else {
            return time / 1000 / 60 + ":" + time / 1000 % 60;
        }
    }
}
