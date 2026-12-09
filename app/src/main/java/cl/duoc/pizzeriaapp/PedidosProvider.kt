package cl.duoc.pizzeriaapp

import android.content.*
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/** Proveedor de solo lectura para exportar pedidos. */
class PedidosProvider : ContentProvider() {
    companion object { val URI: Uri = Uri.parse("content://cl.duoc.pizzeriaapp.provider/pedidos") }

    override fun onCreate() = true

    override fun query(uri: Uri, projection: Array<String>?, selection: String?,
                       args: Array<String>?, order: String?): Cursor {
        require(uri.path == "/pedidos") { "URI no soportada: $uri" }
        val repo = (context!!.applicationContext as PizzeriaApplication).contenedor.repositorioPedidos
        return MatrixCursor(arrayOf("_id", "cliente", "estado", "total")).apply {
            repo.pedidos.value.forEach {
                addRow(arrayOf<Any>(it.id, it.cliente.nombre, it.estado.descripcion, it.calcularTotal().total))
            }
        }
    }

    override fun getType(uri: Uri) = "vnd.android.cursor.dir/vnd.cl.duoc.pizzeriaapp.pedidos"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun delete(uri: Uri, s: String?, a: Array<String>?): Int = throw UnsupportedOperationException()
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?): Int =
        throw UnsupportedOperationException()
}