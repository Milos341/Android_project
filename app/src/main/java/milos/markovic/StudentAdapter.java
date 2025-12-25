
package milos.markovic;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class StudentAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<CharacterModel> students;

    private DbHelper dbHelper;


    public StudentAdapter(Context context) {
        this.context = context;
        // inicijalizacije liste
        students = new ArrayList<>();

        dbHelper = new DbHelper(context);
    }

    public void addElement(CharacterModel element){
        students.add(element);
        notifyDataSetChanged();     // obavestavamo da je doslo do promene
    }

    public void removeElement(CharacterModel element){
        students.remove(element);
        notifyDataSetChanged();
    }

    public void clear() {
        students.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return students.size();
    }

    @Override
    public Object getItem(int position) {
        if(position >= 0) {
            return students.get(position);
        } else{
            return null;
        }
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.student_list_item, null);

            ViewHolder vh = new ViewHolder();
            vh.img = convertView.findViewById(R.id.imgList);
            vh.txtIP = convertView.findViewById(R.id.tvImePrezime);
            vh.txtBI = convertView.findViewById(R.id.tvBrIndeksa);
            vh.cb = convertView.findViewById(R.id.cb);

            convertView.setTag(vh);     // pamti stanje
        }

        CharacterModel character = (CharacterModel) getItem(position);

        ViewHolder viewHolder = (ViewHolder) convertView.getTag();

        viewHolder.img.setImageDrawable(character.getImage());
        viewHolder.txtIP.setText(character.getImePrezime());
        viewHolder.txtBI.setText(character.getBrIndeksa());

        viewHolder.cb.setOnCheckedChangeListener(null);
        viewHolder.cb.setChecked(false);

        viewHolder.cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                new android.app.AlertDialog.Builder(context)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete this student?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteStudent(character.getUsername());
                            if(deleted){
                                removeElement(character);
                            }else{
                                buttonView.setChecked(false);
                                android.widget.Toast.makeText(context, "Failed to delete from Data Base!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            buttonView.setChecked(false);
                        })
                        .show();
            }
        });

        return convertView;
    }

    // da ne bismo stalno pozivali findViewById(), optimizacija koda
    private class ViewHolder {
        public ImageView img;
        public TextView txtIP;
        public TextView txtBI;
        android.widget.CheckBox cb;
    }
}
