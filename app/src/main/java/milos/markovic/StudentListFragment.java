package milos.markovic;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link StudentListFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class StudentListFragment extends Fragment {

    ListView students;
    TextView emptyText;
    private StudentAdapter adapter;

    private DbHelper db;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public StudentListFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment StudentListFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static StudentListFragment newInstance(String param1, String param2) {
        StudentListFragment fragment = new StudentListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

        adapter = new StudentAdapter(requireContext());
        */

        db = new DbHelper(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_list, container, false);

        students = view.findViewById(R.id.lv1);
        emptyText = view.findViewById(R.id.tw1);

        students.setEmptyView(emptyText);

        adapter = new StudentAdapter(getContext());
        students.setAdapter(adapter);

        loadStudents();

        students.setOnItemClickListener((parent, view1, position, id) -> {
            CharacterModel student = (CharacterModel) adapter.getItem(position);

            db.getWritableDatabase().delete(DbHelper.TABLE_NAME,
                    DbHelper.COLUMN_USERNAME + "=?",
                    new String[]{student.getBrIndeksa()}
            );
            loadStudents();
            //return true;
        });

        return view;
    }

    private void loadStudents(){
        adapter.clear();

        User[] users = db.readStudents();
        if(users != null){
            for(User u : users){
                adapter.addElement(new CharacterModel(
                        getResources().getDrawable(R.drawable.ic_student),
                        u.getmName() + " " + u.getmSurname(),
                        u.getmSurname(), u.getmUsername()
                ));
            }
        }
    }
}