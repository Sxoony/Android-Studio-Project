package com.example.itmba2_b33project;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.example.itmba2_b33project.models.Memory;
import java.util.List;

public class GalleryAdapter extends BaseAdapter {
    private Context context;
    private List<Memory> memoryList;

    public GalleryAdapter(Context context, List<Memory> memoryList) {
        this.context = context;
        this.memoryList = memoryList;
    }

    @Override
    public int getCount() {
        return memoryList.size();
    }

    @Override
    public Object getItem(int position) {
        return memoryList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view;
        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_gallery, parent, false);
        } else {
            view = convertView;
        }

        ImageView imageView = view.findViewById(R.id.imgGalleryItem);
        Memory memory = memoryList.get(position);

        if (memory.getImagePath() != null) {
            imageView.setImageURI(Uri.parse(memory.getImagePath()));
        }

        return view;
    }
}
