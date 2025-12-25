package milos.markovic;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class SessionAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<CharacterModel2> sessions;
    private SimpleDateFormat displaySdf;

    public SessionAdapter(Context context, SimpleDateFormat displaySdf) {
        this.context = context;
        this.displaySdf = displaySdf;
        sessions = new ArrayList<>();
    }

    public void addElement(CharacterModel2 element){
        sessions.add(element);
        notifyDataSetChanged();     // obavestavamo da je doslo do promene
    }

    public void removeElement(CharacterModel2 element){
        sessions.remove(element);
        notifyDataSetChanged();
    }

    public void clear() {
        sessions.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return sessions.size();
    }

    @Override
    public Object getItem(int position) {
        if(position >= 0 && position < sessions.size()){
            return sessions.get(position);
        } else {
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
            convertView = inflater.inflate(R.layout.session_list_item, null);

            ViewHolder vh = new ViewHolder();
            vh.sessionNumber = convertView.findViewById(R.id.tvSession);
            vh.date = convertView.findViewById(R.id.tvDate);
            vh.stanje = convertView.findViewById(R.id.tvStanje);

            convertView.setTag(vh);     // pamti stanje
        }

        CharacterModel2 session = (CharacterModel2) getItem(position);

        if(session != null){
            ViewHolder viewHolder = (ViewHolder) convertView.getTag();

            viewHolder.sessionNumber.setText(session.getSession());

            if(session.getDate() != null){
                viewHolder.date.setText(displaySdf.format(session.getDate()));
            }
            viewHolder.stanje.setText(session.getStanje());
        }

        return convertView;
    }

    private class ViewHolder {
        public TextView sessionNumber;
        public TextView date;
        public TextView stanje;
    }
}
