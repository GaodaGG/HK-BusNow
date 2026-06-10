package com.gg.busStation.ui.adapter;

import android.content.res.TypedArray;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.gg.busStation.R;
import com.gg.busStation.data.bus.Route;
import com.gg.busStation.data.layout.ListItemData;
import com.gg.busStation.function.BusDataManager;
import com.gg.busStation.function.database.DataBaseHelper;
import com.gg.busStation.function.database.dao.FeatureDAO;
import com.gg.busStation.function.database.dao.FeatureDAOImpl;
import com.gg.busStation.function.database.dao.HistoryDAO;
import com.gg.busStation.function.database.dao.HistoryDAOImpl;
import com.gg.busStation.ui.fragment.StopBottomSheetDialog;
import com.gg.busStation.ui.layout.ListItemView;

import java.util.List;
import com.gg.busStation.function.AppExecutors;

public class MainAdapter extends ListAdapter<ListItemData, MainAdapter.ViewHolder> {
    private static final DiffUtil.ItemCallback<ListItemData> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull ListItemData oldItem, @NonNull ListItemData newItem) {
            return oldItem.getStopNumber().equals(newItem.getStopNumber()) &&
                    oldItem.getCo().equals(newItem.getCo()) &&
                    oldItem.getRouteSeq() == newItem.getRouteSeq() &&
                    oldItem.getService_type().equals(newItem.getService_type());
        }

        @Override
        public boolean areContentsTheSame(@NonNull ListItemData oldItem, @NonNull ListItemData newItem) {
            return oldItem.equals(newItem);
        }
    };
    private final FragmentActivity mActivity;
    private final boolean isSearch;
    private final HistoryDAO historyDAO;
    private final int itemForegroundResId;
    private final int moreButtonForegroundResId;

    public MainAdapter(FragmentActivity context, boolean isSearch) {
        super(DIFF_CALLBACK);
        this.mActivity = context;
        this.isSearch = isSearch;

        DataBaseHelper dbHelper = DataBaseHelper.getInstance(mActivity);
        historyDAO = new HistoryDAOImpl(dbHelper.getDatabase());

        TypedArray typedArray = mActivity.getTheme().obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackgroundBorderless});
        itemForegroundResId = typedArray.getResourceId(0, 0);
        typedArray.recycle();

        TypedArray typedArray2 = mActivity.getTheme().obtainStyledAttributes(R.style.Theme_BusStation, new int[]{android.R.attr.selectableItemBackgroundBorderless});
        moreButtonForegroundResId = typedArray2.getResourceId(0, 0);
        typedArray2.recycle();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ListItemView listItemView = new ListItemView(mActivity);
        listItemView.setForeground(AppCompatResources.getDrawable(mActivity, itemForegroundResId));
        
        ViewHolder holder = new ViewHolder(listItemView);
        
        holder.itemView.setOnClickListener(view -> {
            int position = holder.getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                ListItemData listItemData = getItem(position);
                new StopBottomSheetDialog(listItemData).show(mActivity.getSupportFragmentManager(), StopBottomSheetDialog.TAG);
                AppExecutors.diskIO().execute(() -> 
                    historyDAO.insert(listItemData.getRouteId(), listItemData.getRouteSeq(), false)
                );
            }
        });

        if (!isSearch) {
            holder.itemView.findViewById(R.id.more_button).setOnClickListener(view -> {
                int position = holder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    showMenu(view, getItem(position));
                }
            });
            holder.itemView.findViewById(R.id.more_button).setForeground(AppCompatResources.getDrawable(mActivity, moreButtonForegroundResId));
        }
        
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ListItemData listItemData = getItem(position);
        holder.getView().setData(listItemData);
    }


    @Override
    public void onCurrentListChanged(@NonNull List<ListItemData> previousList, @NonNull List<ListItemData> currentList) {
        super.onCurrentListChanged(previousList, currentList);
    }

    private void showMenu(View moreButtion, ListItemData listItemData) {
        PopupMenu popupMenu = new PopupMenu(mActivity, moreButtion);
        popupMenu.inflate(R.menu.bus_item_menu);

        int routeId = listItemData.getRouteId();
        int routeSeq = listItemData.getRouteSeq();

        if (historyDAO.getPinnedIndex(routeId, routeSeq) != 0) {
            popupMenu.getMenu().findItem(R.id.bus_menu_pin).setVisible(false);
            popupMenu.getMenu().findItem(R.id.bus_menu_unpin).setVisible(true);
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.bus_menu_pin) {
                AppExecutors.diskIO().execute(() -> {
                    historyDAO.pinHistory(routeId, routeSeq);
                    AppExecutors.mainThread().execute(this::refreshList);
                });
                return true;
            } else if (itemId == R.id.bus_menu_unpin) {
                AppExecutors.diskIO().execute(() -> {
                    historyDAO.unpinHistory(routeId, routeSeq);
                    AppExecutors.mainThread().execute(this::refreshList);
                });
                return true;
            } else if (itemId == R.id.bus_menu_delete) {
                AppExecutors.diskIO().execute(() -> {
                    historyDAO.delete(routeId, routeSeq);
                    AppExecutors.mainThread().execute(this::refreshList);
                });
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    public void refreshList() {
        AppExecutors.diskIO().execute(() -> {
            SQLiteDatabase database = DataBaseHelper.getInstance(mActivity).getDatabase();
            FeatureDAO featureDAO = new FeatureDAOImpl(database);
            List<Route> allHistory = historyDAO.getAllHistory();
            List<ListItemData> data = BusDataManager.routesToListItemData(mActivity, allHistory, featureDAO);
            
            AppExecutors.mainThread().execute(() -> {
                submitList(data);
                if (data.isEmpty()) {
                    mActivity.findViewById(R.id.main_error_layout).setVisibility(View.VISIBLE);
                } else {
                    mActivity.findViewById(R.id.main_error_layout).setVisibility(View.GONE);
                }
            });
        });
    }

    @lombok.Getter
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ListItemView view;

        public ViewHolder(ListItemView view) {
            super(view);
            this.view = view;
        }

    }
}
