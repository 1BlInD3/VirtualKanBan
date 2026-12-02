package com.fusetech.virtualkanban.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fusetech.virtualkanban.activities.MainActivity
import com.fusetech.virtualkanban.adapters.KihelyezesKontenerAdapter
import com.fusetech.virtualkanban.dataItems.KihelyezesKontenerElemek
import com.fusetech.virtualkanban.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import com.fusetech.virtualkanban.fragments.IgenyKontenerKiszedesCikkKiszedes.Companion.isSent
import com.fusetech.virtualkanban.activities.MainActivity.Companion.sz0x
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.withContext
import java.lang.Exception

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
private const val TAG = "KihelyezesListaFragment"

@Suppress("UNCHECKED_CAST")
class KihelyezesListaFragment : Fragment(), KihelyezesKontenerAdapter.KihelyezesListener {
    private var param1: String? = null
    private var param2: String? = null
    val myList: ArrayList<KihelyezesKontenerElemek> = ArrayList()

    private var recycler: RecyclerView? = null
    private var kihelyezes: Button? = null
    private var mainActivity: MainActivity? = null
    private var szerelohely: String? = null
    private var myView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        myView = inflater.inflate(R.layout.kihelyezes_header, container, false)
        mainActivity = activity as MainActivity
        kihelyezes = myView?.findViewById(R.id.kihelyezesBtn)
        recycler = myView?.findViewById(R.id.recKihelyezesLista)
        recycler?.adapter = KihelyezesKontenerAdapter(myList, this)
        recycler?.layoutManager = LinearLayoutManager(myView?.context)
        recycler?.setHasFixedSize(true)
        myList.clear()
        getData()
        Log.d(TAG, "onCreateView: $myList")
        kihelyezes?.setOnClickListener {
            kihelyezes?.setBackgroundResource(R.drawable.disabled)
            kihelyezes?.isEnabled = false
            mainActivity?.kihelyezes?.progressBarOn()

            CoroutineScope(IO).launch {
                try {
                    var a = 0
                    var b = 0
                    for (i in 0 until myList.size) {
                        isSent = false
                        if (myList[i].kiadva != 0.0) {
                            b++
                            mainActivity?.sendKihelyezesXmlData(
                                myList[i].vonalkod,
                                sz0x,
                                myList[i].kiadva.toDouble(),
                                "21",
                                "01",
                                szerelohely!!
                            )
                            if (isSent) {
                                if (mainActivity!!.updateCikkAfterSend(myList[i].id)) {
                                    a++
                                }
                            }
                        }
                    }

                    if (a == b) {
                        val kontenerList: ArrayList<String> = ArrayList()
                        for(i in 0 until myList.size){
                           kontenerList.add(myList[i].kontenerID.toString())
                        }
                        val list = kontenerList.distinct()
                        Log.d(TAG, "onCreateView: $list")
                        for (i in 0 until list.size){
                            mainActivity?.closeItem(list[i])
                        }
                        mainActivity?.checkCloseContainer()
                        Log.d(TAG, "Minden cikk lefutott")
                    } else {
                        mainActivity?.checkCloseContainer()
                        withContext(Dispatchers.Main) {
                            mainActivity?.setAlert("Maradt tétel a konténerben, lépj bele megint")
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        mainActivity?.setAlert("${e.message}")
                    }
                } finally {
                    withContext(Dispatchers.Main) {
                        mainActivity?.kihelyezes?.progressBarOff()
                        kihelyezes?.isEnabled = true
                        kihelyezes?.setBackgroundResource(R.drawable.blue_button_select)
                        if (mainActivity?.isWifiConnected()!!){
                            MainActivity.wifiInfo = mainActivity?.getMacAndSignalStrength()!!
                        }
                    }
                }
            }
        }
        return myView
    }

    @SuppressLint("NotifyDataSetChanged")
    fun getData() {
        val myItems: ArrayList<KihelyezesKontenerElemek> =
            arguments?.getSerializable("KIHELYEZESLISTA") as ArrayList<KihelyezesKontenerElemek>
        for (i in 0 until myItems.size) {
            myList.add(
                KihelyezesKontenerElemek(
                    myItems[i].id,
                    myItems[i].vonalkod,
                    myItems[i].megjegyzes1,
                    myItems[i].megjegyzes2,
                    myItems[i].intrem,
                    myItems[i].igenyelve,
                    myItems[i].kiadva,
                    myItems[i].kontenerID
                )
            )
            recycler?.adapter?.notifyDataSetChanged()
        }
        szerelohely = arguments?.getString("KIHELYEZESHELY") as String
    }

    override fun kihelyezesClick(pos: Int) {
        Log.d(TAG, "kihelyezesClick: ${myList[pos]}")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: ")
        myView = null
        recycler = null
        recycler?.adapter = null
        kihelyezes = null
        szerelohely = null
        mainActivity = null
    }
}
