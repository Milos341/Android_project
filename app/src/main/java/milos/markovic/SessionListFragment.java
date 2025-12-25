
package milos.markovic;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SessionListFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SessionListFragment extends Fragment {

    private CalendarView calendarView;
    private Button buttonSubmit;
    private ListView lvCalendar;
    private TextView emptyTxt;
    private SessionAdapter adapter;
    private DbHelper db;
    //private String selectedDate;
    //private ArrayList<CharacterModel2> sessions;
    private HttpHelper httpHelper;
    private long selectedDate = -1;
    private int sessionCounter = 1;
    private SimpleDateFormat dbSdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displaySdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());


    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public SessionListFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SessionListFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SessionListFragment newInstance(String param1, String param2) {
        SessionListFragment fragment = new SessionListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        db = new DbHelper(requireContext());
        httpHelper = new HttpHelper();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_session_list, container, false);

        calendarView = view.findViewById(R.id.cvFSL);
        buttonSubmit = view.findViewById(R.id.btSubmit);
        lvCalendar = view.findViewById(R.id.lvSLF);
        emptyTxt = view.findViewById(R.id.emptyTxt);

        lvCalendar.setEmptyView(emptyTxt);

        Calendar minDate = Calendar.getInstance();
        minDate.set(2024, Calendar.DECEMBER, 15);
        calendarView.setMinDate(minDate.getTimeInMillis());

        //sessions = new ArrayList<>();
        adapter = new SessionAdapter(getContext(), displaySdf);
        lvCalendar.setAdapter(adapter);

        lvCalendar.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CharacterModel2 session = (CharacterModel2) adapter.getItem(position);

                if(session != null && session.getDate() != null){
                    Intent intent = new Intent(getActivity(), ResultsActivity.class);
                    intent.putExtra("sessionName", session.getSession());
                    intent.putExtra("sessionDate", displaySdf.format(session.getDate()));
                    intent.putExtra("sessionStatus", session.getStanje());
                    startActivity(intent);
                }
            }
        });

        // datum koji smo odabrali
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, dayOfMonth, 0, 0, 0);
                selectedDate = calendar.getTimeInMillis();

                loadSessionsForDate(selectedDate);
            }
        });

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedDate == -1) {
                    Toast.makeText(getActivity(), "Select a date", Toast.LENGTH_SHORT).show();
                    return;
                }

                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(selectedDate);
                Date date = cal.getTime();

                // Odredjivanje statusa
               //String status = date.getTime() >= System.currentTimeMillis() ? "UPCOMING" : "PAST";
                String status = dbSdf.format(date).equals(dbSdf.format(new Date())) || date.after(new Date())
                        ? "UPCOMING"
                        : "PAST";

                String sessionName = "session" + sessionCounter;
                String description = "Description";
                String endOfVotingTime = dbSdf.format(date) + " 18:48:00";





                // kreiranje JSON objekta
                JSONObject sessionJson = new JSONObject();
                try {
                    sessionJson.put("date", dbSdf.format(date) + "T10:00:00Z"); // Format za server
                    sessionJson.put("sessionName", sessionName);
                    sessionJson.put("description", description);
                    sessionJson.put("endOfVotingTime", endOfVotingTime); // Dodaj sekunde i Z za UTC
                } catch (org.json.JSONException e){
                    Toast.makeText(getActivity(), "Error creating session data", Toast.LENGTH_SHORT).show();
                    return;
                }

                // POST
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject response = httpHelper.postJSONObjectFromURL("http://10.198.71.165:8080/api/session", sessionJson);
                            if (response != null && response.has("message") && "Session created".equals(response.getString("message"))) {
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        boolean added = db.addSession(dbSdf.format(date), sessionName, description, endOfVotingTime);
                                        if (added) {
                                            db.initVotesForSession(sessionName, dbSdf.format(date));
                                            CharacterModel2 newSession = new CharacterModel2(sessionName, date, status);
                                            adapter.addElement(newSession);
                                            sessionCounter++;
                                            Toast.makeText(getActivity(), "Session added successfully", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(getActivity(), "Failed to save locally", Toast.LENGTH_SHORT).show();
                                        }
                                        loadSessionsForDate(selectedDate);
                                    }
                                });
                            } else {
                                // sačuvaj lokalno ako server nije dostupan
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        boolean added = db.addSession(dbSdf.format(date), sessionName, description, endOfVotingTime);
                                        if (added) {
                                            db.initVotesForSession(sessionName, dbSdf.format(date));
                                            CharacterModel2 newSession = new CharacterModel2(sessionName, date, status);
                                            adapter.addElement(newSession);
                                            sessionCounter++;
                                            Toast.makeText(getActivity(), "Session added locally (server unavailable)", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(getActivity(), "Failed to add session", Toast.LENGTH_SHORT).show();
                                        }
                                        loadSessionsForDate(selectedDate);
                                    }
                                });
                            }
                        } catch (Exception e) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    boolean added = db.addSession(dbSdf.format(date), sessionName, description, endOfVotingTime);
                                    if (added) {
                                        db.initVotesForSession(sessionName, dbSdf.format(date));
                                        CharacterModel2 newSession = new CharacterModel2(sessionName, date, status);
                                        adapter.addElement(newSession);
                                        sessionCounter++;
                                        Toast.makeText(getActivity(), "Session added locally (network error: " + e.getMessage() + ")", Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(getActivity(), "Failed to add session", Toast.LENGTH_SHORT).show();
                                    }
                                    loadSessionsForDate(selectedDate);
                                }
                            });
                        }
                    }
                }).start();


            }
        });

        return view;
    }

    private void loadSessionsForDate(long dateMillis) {
        adapter.clear();

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateMillis);
        String dateStr = dbSdf.format(cal.getTime());

        List<Session> sessions = db.getSessionsByDate(dateStr);
        sessionCounter = sessions.size() + 1; // sledeći broj za novu sesiju

        for (Session s : sessions) {
            try {
                Date d = dbSdf.parse(s.getmDate());
               // String status = d.getTime() >= System.currentTimeMillis() ? "UPCOMING" : "PAST";
                String status = dbSdf.format(d).equals(dbSdf.format(new Date())) || d.after(new Date())
                        ? "UPCOMING"
                        : "PAST";

                adapter.addElement(new CharacterModel2(s.getmName(), d, status));
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
    }
}