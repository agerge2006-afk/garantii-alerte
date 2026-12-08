package ro.garantii.alerte;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.parseColor("#111827"));
        tv.setTextColor(Color.parseColor("#FBBF24"));
        tv.setPadding(48, 96, 48, 96);
        tv.setTextSize(20f);
        tv.setText("MainActivity a pornit!");

        setContentView(tv);
    }
}
