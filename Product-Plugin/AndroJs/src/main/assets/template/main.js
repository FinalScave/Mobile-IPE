importPackage(android.view)
importPackage(android.widget)

function toast(text) {
    Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
}

var button = new Button(activity)
button.setText("按钮")
button.setOnClickListener(function(v) {
    toast("Hello World!")
})
activity.setContentView(button)
