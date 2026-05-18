import { CurrencyPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

type Tab = 'dashboard' | 'products' | 'customers' | 'orders';
type OrderStatus = 'CREATED' | 'PAID' | 'SHIPPED' | 'CANCELLED';

interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
}

interface Customer {
  id: number;
  name: string;
  email: string;
  address: string;
}

interface OrderItem {
  id: number;
  product: Product;
  quantity: number;
  unitPrice: number;
}

interface CustomerOrder {
  id: number;
  customer: Customer;
  items: OrderItem[];
  totalAmount: number;
  status: OrderStatus;
  createdAt: string;
}

interface ProductForm {
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
}

interface CustomerForm {
  name: string;
  email: string;
  address: string;
}

interface OrderForm {
  customerId: number | null;
  items: Array<{
    productId: number | null;
    quantity: number;
  }>;
}

@Component({
  selector: 'app-root',
  imports: [CurrencyPipe, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8085/api';

  readonly activeTab = signal<Tab>('dashboard');
  readonly products = signal<Product[]>([]);
  readonly customers = signal<Customer[]>([]);
  readonly orders = signal<CustomerOrder[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly success = signal('');
  readonly editingProductId = signal<number | null>(null);
  readonly editingCustomerId = signal<number | null>(null);

  productForm: ProductForm = this.emptyProductForm();
  customerForm: CustomerForm = this.emptyCustomerForm();
  orderForm: OrderForm = this.emptyOrderForm();

  readonly pageTitle = computed(() => {
    const titles: Record<Tab, string> = {
      dashboard: 'Dashboard',
      products: 'Products',
      customers: 'Customers',
      orders: 'Orders'
    };
    return titles[this.activeTab()];
  });

  readonly orderTotal = computed(() =>
    this.orders().reduce((sum, order) => sum + Number(order.totalAmount), 0)
  );

  ngOnInit(): void {
    this.loadData();
  }

  setTab(tab: Tab): void {
    this.activeTab.set(tab);
    this.clearMessages();
  }

  loadData(): void {
    this.loading.set(true);
    this.clearMessages();

    forkJoin({
      products: this.http.get<Product[]>(`${this.apiUrl}/products`),
      customers: this.http.get<Customer[]>(`${this.apiUrl}/customers`),
      orders: this.http.get<CustomerOrder[]>(`${this.apiUrl}/orders`)
    }).subscribe({
      next: ({ products, customers, orders }) => {
        this.products.set(products);
        this.customers.set(customers);
        this.orders.set(this.sortOrders(orders));
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to load ecommerce data')
    });
  }

  saveProduct(): void {
    const request = this.editingProductId()
      ? this.http.put<Product>(`${this.apiUrl}/products/${this.editingProductId()}`, this.productForm)
      : this.http.post<Product>(`${this.apiUrl}/products`, this.productForm);

    request.subscribe({
      next: () => {
        this.success.set(this.editingProductId() ? 'Product updated' : 'Product created');
        this.resetProductForm();
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to save product')
    });
  }

  editProduct(product: Product): void {
    this.editingProductId.set(product.id);
    this.productForm = {
      name: product.name,
      description: product.description,
      price: product.price,
      stockQuantity: product.stockQuantity
    };
  }

  deleteProduct(id: number): void {
    this.http.delete<void>(`${this.apiUrl}/products/${id}`).subscribe({
      next: () => {
        this.success.set('Product deleted');
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to delete product')
    });
  }

  resetProductForm(): void {
    this.editingProductId.set(null);
    this.productForm = this.emptyProductForm();
  }

  saveCustomer(): void {
    const request = this.editingCustomerId()
      ? this.http.put<Customer>(`${this.apiUrl}/customers/${this.editingCustomerId()}`, this.customerForm)
      : this.http.post<Customer>(`${this.apiUrl}/customers`, this.customerForm);

    request.subscribe({
      next: () => {
        this.success.set(this.editingCustomerId() ? 'Customer updated' : 'Customer created');
        this.resetCustomerForm();
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to save customer')
    });
  }

  editCustomer(customer: Customer): void {
    this.editingCustomerId.set(customer.id);
    this.customerForm = {
      name: customer.name,
      email: customer.email,
      address: customer.address
    };
  }

  deleteCustomer(id: number): void {
    this.http.delete<void>(`${this.apiUrl}/customers/${id}`).subscribe({
      next: () => {
        this.success.set('Customer deleted');
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to delete customer')
    });
  }

  resetCustomerForm(): void {
    this.editingCustomerId.set(null);
    this.customerForm = this.emptyCustomerForm();
  }

  createOrder(): void {
    const payload = {
      customerId: this.orderForm.customerId,
      items: this.orderForm.items
        .filter((item) => item.productId && item.quantity > 0)
        .map((item) => ({
          productId: item.productId,
          quantity: Number(item.quantity)
        }))
    };

    this.http.post<CustomerOrder>(`${this.apiUrl}/orders`, payload).subscribe({
      next: () => {
        this.success.set('Order created');
        this.orderForm = this.emptyOrderForm();
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to create order')
    });
  }

  addOrderItem(): void {
    this.orderForm.items.push({ productId: null, quantity: 1 });
  }

  removeOrderItem(index: number): void {
    if (this.orderForm.items.length > 1) {
      this.orderForm.items.splice(index, 1);
    }
  }

  updateOrderStatus(orderId: number, status: OrderStatus): void {
    this.http.patch<CustomerOrder>(`${this.apiUrl}/orders/${orderId}/status?status=${status}`, {}).subscribe({
      next: () => {
        this.success.set('Order status updated');
        this.loadData();
      },
      error: (error: HttpErrorResponse) => this.handleError(error, 'Unable to update order status')
    });
  }

  private emptyProductForm(): ProductForm {
    return {
      name: '',
      description: '',
      price: 0,
      stockQuantity: 0
    };
  }

  private emptyCustomerForm(): CustomerForm {
    return {
      name: '',
      email: '',
      address: ''
    };
  }

  private emptyOrderForm(): OrderForm {
    return {
      customerId: null,
      items: [{ productId: null, quantity: 1 }]
    };
  }

  private sortOrders(orders: CustomerOrder[]): CustomerOrder[] {
    return [...orders].sort((a, b) => b.id - a.id);
  }

  private clearMessages(): void {
    this.error.set('');
    this.success.set('');
  }

  private handleError(error: HttpErrorResponse, fallback: string): void {
    const message = typeof error.error?.error === 'string' ? error.error.error : fallback;
    this.error.set(message);
    this.loading.set(false);
  }
}
