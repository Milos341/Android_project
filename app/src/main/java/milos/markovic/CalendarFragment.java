
package milos.markovic;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CalendarFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CalendarFragment extends Fragment {

    private ListView listView;
    private CalendarView calendarView;
    private DbHelper dbHelper;
    private ArrayAdapter<Session> adapter;
    private List<Session> sessions;
    private String selectedDate;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public CalendarFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CalendarFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CalendarFragment newInstance(String param1, String param2) {
        CalendarFragment fragment = new CalendarFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        listView = view.findViewById(R.id.lwSessions);

        dbHelper = new DbHelper(getContext());
        sessions = new ArrayList<>();
        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, sessions);
        listView.setAdapter(adapter);

        java.util.Calendar minDate = java.util.Calendar.getInstance();
        minDate.set(2024, java.util.Calendar.DECEMBER, 15); // mjeseci idu od 0 do 11



        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            selectedDate = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth);
            updateSessionList();
        });

        listView.setOnItemClickListener((parent, view1, position, id) -> {
            Session session = sessions.get(position);
            String sessionId = null;
            // Pronađi _id sesije iz MainActivity.sessionList
            for (JSONObject jsonSession : MainActivity.sessionList) {
                try {
                    String jsonDate = DbHelper.normalizeDate(jsonSession.getString("date"));
                    String jsonName = jsonSession.getString("sessionName");
                    if (jsonDate.equals(session.getmDate()) && jsonName.equals(session.getmName())) {
                        sessionId = jsonSession.getString("_id");
                        break;
                    }
                } catch (Exception e) {
                    Log.e("CalendarFragment", "Error finding sessionId: " + e.getMessage(), e);
                }
            }

            Intent intent = new Intent(getActivity(), DecideActivity.class);
            intent.putExtra("SESSION_ID", sessionId);
            intent.putExtra("SESSION_NAME", session.getmName());
            intent.putExtra("SESSION_DATE", session.getmDate());
            intent.putExtra("SESSION_DESCRIPTION", session.getmDescription());
            intent.putExtra("SESSION_END", session.getmEndOfVotingTime());
            startActivity(intent);
        });

        return view;
    }

    private void updateSessionList() {
        sessions.clear();
        sessions.addAll(dbHelper.getSessionsByDate(selectedDate));
        adapter.notifyDataSetChanged();
    }
}