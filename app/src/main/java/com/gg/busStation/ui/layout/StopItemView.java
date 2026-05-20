package com.gg.busStation.ui.layout;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.TypedArray;
import android.icu.util.Calendar;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gg.busStation.data.bus.ETA;
import com.gg.busStation.data.layout.ListItemData;
import com.gg.busStation.data.layout.StopItemData;
import com.gg.busStation.databinding.ItemBusExpendBinding;
import com.gg.busStation.function.AppExecutors;
import com.gg.busStation.function.BusDataManager;
import com.gg.busStation.function.Tools;
import com.gg.busStation.function.database.DataBaseHelper;
import com.gg.busStation.function.feature.CompanyManager;
import com.gg.busStation.function.feature.co.Company;
import com.google.android.material.motion.MotionUtils;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

public class StopItemView extends LinearLayout {
    private ItemBusExpendBinding binding;
    @Getter
    private boolean isOpen = false;
    private int openHeight;
    private int closeHeight;

    private int updateCounter = 0;
    private boolean isReceiverRegistered = false;
    //记录上次更新时间 防止多次更新 比如从后台切回前台
    private int lastUpdateTime = Calendar.getInstance().get(java.util.Calendar.MINUTE);

    // 保存最近一次获取的ETA数据
    @Getter
    private List<ETA> lastEtaList = new ArrayList<>();

    private final BroadcastReceiver updateTimeReciver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            int updateTime = Calendar.getInstance().get(java.util.Calendar.MINUTE);
            if (Intent.ACTION_TIME_TICK.equals(action) && updateTime - lastUpdateTime >= 1) {
                updateTime(context, false);
                lastUpdateTime = updateTime;
            }
        }
    };

    public StopItemView(@NonNull Context context) {
        super(context);
        initView(context);
    }

    public StopItemView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public StopItemView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    private void initView(Context context) {
        binding = ItemBusExpendBinding.inflate(LayoutInflater.from(context), this, true);
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackgroundBorderless});
        setForeground(typedArray.getDrawable(0));
        setOrientation(VERTICAL);
        setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, // 确保宽度为 match_parent
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        binding.dialogTimeList.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        binding.dialogTimeList.setAdapter(new ETAAdapter());
        binding.dialogTimeList.setNestedScrollingEnabled(false);

        // 设置点击监听器来处理展开/收起
        setOnClickListener(view -> {
            if (!isOpen) getETA(context, view);
            toggle();
        });
    }

    private ETAAdapter getEtaAdapter() {
        return (ETAAdapter) binding.dialogTimeList.getAdapter();
    }

    private void showEmptyState(String message) {
        binding.dialogTimeList.setVisibility(GONE);
        binding.dialogTimeEmpty.setVisibility(VISIBLE);
        binding.dialogTimeEmpty.setText(message);
    }

    private void showEtaList(List<ETAAdapter.ETAItem> items) {
        binding.dialogTimeEmpty.setVisibility(GONE);
        binding.dialogTimeList.setVisibility(VISIBLE);
        getEtaAdapter().submitList(items);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        registerTimeReceiver();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        unregisterTimeReceiver();
    }

    private void registerTimeReceiver() {
        if (!isReceiverRegistered && isOpen) { // 只有展开状态才需要监听时间更新
            try {
                IntentFilter filter = new IntentFilter();
                filter.addAction(Intent.ACTION_TIME_TICK);
                getContext().registerReceiver(updateTimeReciver, filter);
                isReceiverRegistered = true;
            } catch (Exception e) {

            }
        }
    }

    private void unregisterTimeReceiver() {
        if (isReceiverRegistered) {
            try {
                getContext().unregisterReceiver(updateTimeReciver);
                isReceiverRegistered = false;
            } catch (Exception e) {
            }
        }
    }

    public void setData(StopItemData data) {
        setTag(data.getRouteId() + "_" + data.getStopSeq());

        binding.setData(data);
        binding.listItemLayout.setData(new ListItemData(0, data.getCo(), data.getStopNumber(), data.getHeadline(), data.getContext(), 1, "1", ""));
        binding.executePendingBindings();
        this.isOpen = data.isOpen.get();  // 绑定初始状态

        // 计算初始展开和收起的高度
        this.post(() -> {
            if (closeHeight == 0) {
                closeHeight = binding.listItemLayout.getHeight();
            }

            if (openHeight == 0) {
                openHeight = StopItemView.this.getHeight();
            }

            ViewGroup.LayoutParams layoutParams = StopItemView.this.getLayoutParams();
            switchItemHeight(isOpen, false, layoutParams);
        });

        if (isOpen) {
            registerTimeReceiver();

            ETAView[] etas = data.getEtas();
            if (etas == null) {
                showEmptyState("已无预定班次");
                return;
            }

            List<ETAAdapter.ETAItem> items = new ArrayList<>();
            for (ETAView eta : etas) {
                items.add(new ETAAdapter.ETAItem(eta.getTime(), eta.getRmk(), eta.getCo()));
            }
            showEtaList(items);

            getLayoutParams().height = openHeight;
        } else {
            unregisterTimeReceiver();
        }
    }

    public void updateTime(Context context, boolean ignoreCount) {
        // 每隔5分钟重新获取一次时间
        if (updateCounter == 5 || ignoreCount) {
            getETA(context, this);
            updateCounter = 0;
            return;
        }

        updateCounter++;
        getEtaAdapter().updateTimes();
    }

    public void getETA(Context context, View view) {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        StopItemData data = binding.getData();
        String currentTag = data.getRouteId() + "_" + data.getStopSeq();

        AppExecutors.diskIO().execute(() -> {
            Company company = CompanyManager.getCompanyInstance(data.getCo());
            if (company == null) {
                mainHandler.post(() -> showEmptyState("暂未适配该公司到站时间\n目前仅供查看路线"));
                return;
            }

            List<ETA> etas = company.getETA(data.getRouteId(), data.getBound(), data.getStopSeq(), DataBaseHelper.getInstance(context).getDatabase());
            Log.d("StopItemView", company.getClass().getName());
            Log.d("StopItemView", "getETA: " + etas.toString());

            // 校验 View 是否已经被复用给其他数据了
            if (!currentTag.equals(getTag())) {
                return;
            }

            // 保存ETA数据供外部使用
            lastEtaList = new ArrayList<>(etas);

            if (etas.isEmpty()) {
                mainHandler.post(() -> showEmptyState("已无预定班次"));
                return;
            }

            List<ETAAdapter.ETAItem> items = new ArrayList<>();
            ArrayList<ETAView> etaViews = new ArrayList<>();
            int size = Math.min(etas.size(), 3);
            for (int i = 0; i < size; i++) {
                ETA eta = etas.get(i);
                long time = BusDataManager.getMinutesRemaining(eta.getTime());
                String rmk = eta.getRmk("zh_CN");
                String coName = CompanyManager.getCompanyByCode(eta.getCo()).getName("zh_CN");
                items.add(new ETAAdapter.ETAItem((int) time, rmk, coName));
                etaViews.add(new ETAView(context, (int) time, rmk, coName));
            }
            data.setEtas(etaViews.toArray(new ETAView[0]));

            mainHandler.post(() -> showEtaList(items));
        });
    }

    public void toggle() {
        isOpen = !isOpen;
        binding.getData().isOpen.set(isOpen);

        if (isOpen) {
            registerTimeReceiver();
        } else {
            unregisterTimeReceiver();
        }

        adjustViewHeight(isOpen, getLayoutParams());
    }

    private void adjustViewHeight(boolean isOpen, ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof RecyclerView.LayoutParams recyclerViewLayoutParams) {
            switchItemHeight(isOpen, true, recyclerViewLayoutParams);
        } else {
            switchItemHeight(isOpen, true, layoutParams);
        }
    }

    private void switchItemHeight(boolean isOpen, boolean hasAnimator, ViewGroup.LayoutParams layoutParams) {
        int startHeight = isOpen ? closeHeight : openHeight;
        int endHeight = isOpen ? openHeight : closeHeight;

        if (!hasAnimator) {
            layoutParams.height = endHeight;
            this.setLayoutParams(layoutParams);
            return;
        }

        ValueAnimator valueAnimator = ValueAnimator.ofInt(startHeight, endHeight);
        valueAnimator.setDuration(isOpen ? 250 : 450);

        TimeInterpolator interpolator = MotionUtils.resolveThemeInterpolator(getContext(), com.google.android.material.R.attr.motionEasingStandardInterpolator, new FastOutSlowInInterpolator());
        valueAnimator.setInterpolator(interpolator);

        valueAnimator.addUpdateListener(animation -> {
            layoutParams.height = (int) animation.getAnimatedValue();
            this.setLayoutParams(layoutParams);
        });
        valueAnimator.start();
    }


    public void setContext(String context) {
        binding.getData().setContext(context);
    }

    public void setStopNumber(String stopNumber) {
        binding.getData().setStopNumber(stopNumber);
    }

    public void setHeadline(String headline) {
        binding.getData().setHeadline(headline);
    }

    /**
     * 获取绑定的站点数据
     *
     * @return StopItemData
     */
    public StopItemData getStopData() {
        return binding.getData();
    }

    private static class ETAAdapter extends RecyclerView.Adapter<ETAAdapter.ViewHolder> {
        private final List<ETAItem> items = new ArrayList<>();

        static class ETAItem {
            int time;
            String rmk;
            String co;

            ETAItem(int time, String rmk, String co) {
                this.time = time;
                this.rmk = rmk;
                this.co = co;
            }
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ETAView etaView;

            ViewHolder(ETAView view) {
                super(view);
                this.etaView = view;
            }
        }

        void submitList(List<ETAItem> newItems) {
            items.clear();
            if (newItems != null) {
                items.addAll(newItems);
            }
            notifyDataSetChanged();
        }

        void updateTimes() {
            boolean changed = false;
            for (int i = items.size() - 1; i >= 0; i--) {
                ETAItem item = items.get(i);
                item.time--;
                if (item.time < -1) {
                    items.remove(i);
                    changed = true;
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ETAView view = new ETAView(parent.getContext(), 1, "", "");
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            layoutParams.bottomMargin = Tools.dp2px(parent.getContext(), 4);
            view.setLayoutParams(layoutParams);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ETAItem item = items.get(position);
            holder.etaView.setVisibility(VISIBLE);
            holder.etaView.bind(item.time, item.rmk, item.co);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
