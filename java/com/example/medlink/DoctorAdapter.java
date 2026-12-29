package com.example.medlink;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class DoctorAdapter extends BaseAdapter {

    public interface OnDoctorClickListener {
        void onDoctorClick(DoctorItem doctor);
    }

    public static class DoctorItem {
        public final String uid;
        public final String name;
        public final String specialization;
        public final String hospital;

        public DoctorItem(String uid, String name, String specialization, String hospital) {
            this.uid = uid;
            this.name = name;
            this.specialization = specialization;
            this.hospital = hospital;
        }
    }

    private final LayoutInflater inflater;
    private final List<DoctorItem> doctors;
    private final OnDoctorClickListener listener;

    public DoctorAdapter(Context context, List<DoctorItem> doctors,
                         OnDoctorClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.doctors = doctors;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return doctors.size();
    }

    @Override
    public DoctorItem getItem(int position) {
        return doctors.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_doctor, parent, false);
        }

        DoctorItem doctor = getItem(position);
        TextView name = view.findViewById(R.id.tvDoctorName);
        TextView specialization = view.findViewById(R.id.tvSpecialization);
        TextView hospital = view.findViewById(R.id.tvHospital);

        name.setText("Dr. " + safeText(doctor.name, "Unknown"));
        specialization.setText(safeText(doctor.specialization, "General Physician"));
        hospital.setText(safeText(doctor.hospital, "Unknown Hospital"));
        view.setOnClickListener(v -> listener.onDoctorClick(doctor));
        return view;
    }

    private String safeText(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
